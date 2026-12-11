# 006. 공식 테마 동행 오픈 경합 실험

## 준비

1. 비교할 앱 커밋을 배포하고 Flyway `V49` 적용 여부를 확인합니다. 두 신규 테이블만 추가하므로 이전 애플리케이션 이미지로 롤백해도 기존 API를 사용할 수 있습니다. 롤백할 때 발급 이력 테이블은 보존합니다.
2. 합성 테스트 사용자 100명의 액세스 토큰을 테스트 계정 로그인으로 발급합니다. `user_id,access_token` 형식의 CSV를 권한 `0600`으로 작업 트리 밖에 저장합니다. 토큰은 스크립트 출력과 산출물에 포함되지 않습니다.
3. 관리자 API로 정원 12석, 동일한 일정 조건을 가진 실험 행사 5개를 생성하고 공개합니다. 모든 행사에 신청 시작 시각이 지나고 마감까지 충분한 시간이 남았는지 확인합니다. 별도의 정원 1석 행사와 서로 다른 사용자 2명으로 전체 흐름을 먼저 확인할 수 있습니다.

## 실제 HTTP 요청

부하 발생 위치, 앱 커밋 SHA, 앱·DB 자원, DB 버전, Hikari 최대 커넥션 수, 실험 시작과 종료 시각을 기록합니다. Python 3.10 이상에서 실행합니다.

```bash
python3 scripts/load/official_theme_burst.py \
  --base-url "$QA_BASE_URL" \
  --applicants "$QA_APPLICANT_CSV" \
  --deployment-sha "$QA_DEPLOYMENT_SHA" \
  --event-id 101 102 103 104 105 \
  --output qa-theme-results.jsonl
```

예행연습은 행사 ID 하나와 `--requests 2 --capacity 1`을 지정합니다. 스크립트는 회차마다 조회 API로 신청 상태와 빈 좌석 수를 확인한 뒤, 사용자별 스레드의 시작 신호를 맞춥니다. HTTP 201이 12건, HTTP 409 `OFFICIAL_THEME_SOLD_OUT`이 88건이어야 통과합니다. 예상 밖 응답이 나오면 해당 회차의 원시 결과를 보존하고 종료합니다. 실행 중인 서버에서는 연결·스레드·커넥션 풀 용량에 따라 실제 동시 DB 트랜잭션 수가 달라집니다.

요청이 끝나면 같은 DB의 새 읽기 트랜잭션에서 다음을 확인합니다. ID는 실행에 사용한 값으로 바꿉니다.

```sql
SELECT e.id, e.capacity, e.confirmed_count, COUNT(t.id) AS committed_tickets
FROM official_theme_events e
LEFT JOIN official_theme_tickets t ON t.event_id = e.id AND t.status = 'CONFIRMED'
WHERE e.id IN (101, 102, 103, 104, 105)
GROUP BY e.id, e.capacity, e.confirmed_count
ORDER BY e.id;

SELECT event_id, user_id, id AS ticket_id
FROM official_theme_tickets
WHERE event_id IN (101, 102, 103, 104, 105) AND status = 'CONFIRMED'
ORDER BY event_id, user_id;
```

각 행사의 정원, 확정 인원, 참가권 수가 12인지 확인합니다. 두 번째 결과를 헤더 없는 TSV로 저장해 HTTP 성공 결과와 비교합니다.

```bash
jq -r '.event_id as $event | .responses[] | select(.status == 201) |
  [$event, .user_id, .ticket_id] | @tsv' qa-theme-results.jsonl | sort > qa-http-winners.tsv
sort qa-db-winners.tsv > qa-db-winners.sorted.tsv
diff -u qa-http-winners.tsv qa-db-winners.sorted.tsv
```

## 관측

부하를 실행할 앱의 프로필 목록 끝에 `official-theme-observability`를 추가합니다. 예를 들어 `prod,official-theme-observability`를 사용합니다. Compose 배포에서는 테스트 앱 서비스의 `SPRING_PROFILES_ACTIVE` 값을 서비스 오버라이드로 지정합니다. 프로필은 기존 readiness 경로를 유지하고 Prometheus 히스토그램을 켭니다. `GET /actuator/prometheus`는 관리자 인증이 필요하므로 별도 테스트 관리자 토큰을 파일로 제공하고, 시험이 끝나면 해당 프로필을 비활성화합니다. 토큰이 만료되면 시험 전에 교체합니다.

```yaml
scrape_configs:
  - job_name: official-theme-qa
    scheme: https
    metrics_path: /actuator/prometheus
    scrape_interval: 5s
    authorization:
      type: Bearer
      credentials_file: /run/secrets/qa-metrics-token
    static_configs:
      - targets: ["<QA_HOST>"]
```

Grafana의 Prometheus 데이터 소스에서 아래 표현식을 사용합니다. 요청 결과 파일에는 성공·매진의 클라이언트 관측 p95와 서버의 `X-Request-Id`가 남습니다. 예상 밖 응답은 발생 시각과 요청 ID로 앱 로그에서 찾습니다.

| 패널 | PromQL |
|---|---|
| 발급 API 응답별 요청률 | `sum by (status) (rate(http_server_requests_seconds_count{job="official-theme-qa",method="PUT",uri="/api/v1/official-theme-events/{eventId}/my-ticket"}[1m]))` |
| 성공·충돌 p95 및 p99 | `histogram_quantile(0.95, sum by (le, status) (rate(http_server_requests_seconds_bucket{job="official-theme-qa",method="PUT",uri="/api/v1/official-theme-events/{eventId}/my-ticket",status=~"201\|409"}[1m])))`. p99는 `0.99`를 사용합니다. |
| Hikari 활성·대기 | `hikaricp_connections_active{job="official-theme-qa"}`, `hikaricp_connections_pending{job="official-theme-qa"}` |
| Hikari 획득 지연 | `rate(hikaricp_connections_acquire_seconds_sum{job="official-theme-qa"}[1m]) / rate(hikaricp_connections_acquire_seconds_count{job="official-theme-qa"}[1m])` |

단발 경합에서 5초 스크랩 사이의 짧은 풀 대기는 누락될 수 있습니다. 원인 분석은 더 긴 시험 구간의 지표와 DB 관측을 대조합니다. 히스토그램의 HTTP 409에는 모든 충돌이 포함되므로 `OFFICIAL_THEME_SOLD_OUT`만의 p95는 클라이언트 결과에서 읽습니다.

## 로컬 재현과 결과 기준

```bash
./gradlew mysqlIntegrationTest --tests '*OfficialThemeEventMySqlIntegrationTest'
```

테스트는 루프백 Tomcat에 HTTP 요청을 보내고 MySQL 8.4.9에서 커밋 결과를 별도로 조회합니다. 회차별 기록은 `build/test-results/mysqlIntegrationTest/`의 XML에서 `THEME_BURST`로 찾습니다. 배포 환경의 요청 지연이나 RDS 병목은 배포 환경에서 측정한 값으로 기록합니다.

## 2026-12-11 로컬 실험 결과

루프백 Tomcat, MySQL 8.4.9, Hikari 최대 10개 커넥션에서 정원 12석의 새 행사에 사용자 100명씩 요청했습니다. 지연은 로컬 HTTP 클라이언트 관측값입니다.

| 회차 | 확정 | 매진 | 5xx·타임아웃 | 확정 p95 | 매진 p95 | DB 일치 |
|---|---:|---:|---:|---:|---:|---|
| 1 | 12 | 88 | 0 | 122 ms | 390 ms | 성공 사용자 집합 일치 |
| 2 | 12 | 88 | 0 | 88 ms | 288 ms | 성공 사용자 집합 일치 |
| 3 | 12 | 88 | 0 | 79 ms | 243 ms | 성공 사용자 집합 일치 |
| 4 | 12 | 88 | 0 | 74 ms | 223 ms | 성공 사용자 집합 일치 |
| 5 | 12 | 88 | 0 | 73 ms | 207 ms | 성공 사용자 집합 일치 |
