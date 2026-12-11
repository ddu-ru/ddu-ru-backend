"""Run one or five HTTP claim bursts against explicitly prepared official theme events."""
import argparse
from collections import Counter
from concurrent.futures import ThreadPoolExecutor
import csv
from datetime import datetime, timezone
from http.client import HTTPException
import json
import math
from pathlib import Path
import re
from threading import Barrier
from time import perf_counter
from urllib.error import HTTPError, URLError
from urllib.parse import urlsplit
from urllib.request import HTTPRedirectHandler, Request, build_opener


EVENTS = "/api/v1/official-theme-events"
SOLD_OUT = "OFFICIAL_THEME_SOLD_OUT"


class NoRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


def load_applicants(path):
    with path.open(newline="", encoding="utf-8") as source:
        applicants = [(int(row["user_id"]), row["access_token"].strip()) for row in csv.DictReader(source)]
    if (not applicants or any(user_id <= 0 or not token for user_id, token in applicants)
            or any(len({row[column] for row in applicants}) != len(applicants) for column in (0, 1))):
        raise ValueError("Provide a unique positive user ID and a distinct access token for each applicant.")
    return applicants


def request_json(url, timeout, token=None):
    headers = {"Accept": "application/json"}
    payload = None
    if token:
        headers.update({"Authorization": f"Bearer {token}", "Content-Type": "application/json"})
        payload = b'{"expectedVersion":0}'
    request = Request(url, data=payload, headers=headers, method="PUT" if token else "GET")
    opener = build_opener(NoRedirect())
    start = perf_counter()
    try:
        response = opener.open(request, timeout=timeout)
    except HTTPError as error:
        response = error
    except (OSError, URLError) as error:
        return {"status": None, "transport_error": type(error).__name__,
                "elapsed_ms": round((perf_counter() - start) * 1000, 2)}
    with response:
        try:
            payload = json.loads(response.read())
            data = payload.get("data") if isinstance(payload, dict) else None
        except ValueError:
            data = None
        except (OSError, HTTPException) as error:
            return {"status": response.code, "transport_error": type(error).__name__,
                    "elapsed_ms": round((perf_counter() - start) * 1000, 2)}
        return {"status": response.code, "request_id": response.headers.get("X-Request-Id"),
                "elapsed_ms": round((perf_counter() - start) * 1000, 2),
                "data": data if isinstance(data, dict) else {}}


def burst(url, applicants, timeout):
    ready = Barrier(len(applicants), timeout=10)

    def claim(applicant):
        user_id, token = applicant
        ready.wait()
        response = request_json(url + "/my-ticket", timeout, token)
        data = response.pop("data", {})
        return {"user_id": user_id, "ticket_id": data.get("ticketId"),
                "error_code": data.get("errorCode"), **response}

    with ThreadPoolExecutor(max_workers=len(applicants)) as executor:
        return list(executor.map(claim, applicants))


def p95(rows):
    samples = sorted(row["elapsed_ms"] for row in rows)
    return samples[math.ceil(len(samples) * .95) - 1] if samples else None


def run(args):
    applicants = load_applicants(args.applicants)
    if len(applicants) != args.requests or args.requests <= args.capacity:
        raise ValueError("The manifest must contain the requested number of users, above the event capacity.")
    if len(args.event_id) not in (1, 5) or len(set(args.event_id)) != len(args.event_id):
        raise ValueError("Provide one smoke-test event or five different main-experiment events.")
    targets = [f"{args.base_url.rstrip('/')}{EVENTS}/{event_id}" for event_id in args.event_id]

    with args.output.open("x", encoding="utf-8") as output:
        for event_id, url in zip(args.event_id, targets, strict=True):
            preflight = request_json(url, args.timeout)
            event = preflight.get("data", {}).get("event", {})
            if (preflight["status"] != 200 or event.get("eventId") != event_id
                    or event.get("applicationStatus") != "OPEN" or event.get("capacity") != args.capacity
                    or event.get("remainingSeats") != args.capacity):
                raise ValueError(f"Event {event_id} must be public, open and have every seat available.")

            started_at = datetime.now(timezone.utc).isoformat()
            responses = burst(url, applicants, args.timeout)
            issued = [row for row in responses if row["status"] == 201 and row["ticket_id"] is not None]
            sold_out = [row for row in responses if row["status"] == 409 and row["error_code"] == SOLD_OUT]
            result = {"event_id": event_id, "deployment_sha": args.deployment_sha, "started_at_utc": started_at,
                      "by_http_status": dict(Counter(str(row["status"]) for row in responses)),
                      "issued": len(issued), "sold_out": len(sold_out),
                      "issued_p95_ms": p95(issued), "sold_out_p95_ms": p95(sold_out),
                      "responses": responses}
            output.write(json.dumps(result) + "\n")
            output.flush()
            print(json.dumps({key: value for key, value in result.items() if key != "responses"}))
            if (len(issued) != args.capacity or len(sold_out) != args.requests - args.capacity
                    or len({row["ticket_id"] for row in issued}) != args.capacity):
                raise ValueError(f"Event {event_id} returned unexpected results. See the saved response log.")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base-url", required=True)
    parser.add_argument("--applicants", type=Path, required=True, help="Private CSV with user_id,access_token columns.")
    parser.add_argument("--event-id", type=int, nargs="+", required=True)
    parser.add_argument("--deployment-sha", required=True)
    parser.add_argument("--output", type=Path, required=True, help="New JSONL file for sanitized response evidence.")
    parser.add_argument("--requests", type=int, default=100, choices=range(2, 101), metavar="{2..100}")
    parser.add_argument("--capacity", type=int, default=12)
    parser.add_argument("--timeout", type=float, default=15)
    args = parser.parse_args()
    target = urlsplit(args.base_url)
    if (not target.hostname or target.username or target.password or target.path not in ("", "/")
            or target.query or target.fragment or (target.scheme != "https"
            and not (target.scheme == "http" and target.hostname in ("localhost", "127.0.0.1", "::1")))):
        parser.error("--base-url must name an HTTPS origin or a local HTTP origin.")
    if not re.fullmatch(r"[0-9a-fA-F]{40}", args.deployment_sha):
        parser.error("--deployment-sha must be the full Git commit SHA.")
    if args.capacity < 1 or args.timeout <= 0 or any(event_id < 1 for event_id in args.event_id):
        parser.error("Event ID, capacity and timeout must be positive.")
    try:
        run(args)
    except (ValueError, KeyError, OSError) as error:
        parser.exit(1, f"{error}\n")


if __name__ == "__main__":
    main()
