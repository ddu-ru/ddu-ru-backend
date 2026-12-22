# 004. 배포 파이프라인

> 이 문서를 보면 CI/CD가 어떤 조건에서 실행되고, ECR 이미지가 어떻게 EC2 blue-green 배포로 이어지는지 파악할 수 있습니다.

---

## 한 줄 요약

CI가 성공한 `dev` 브랜치 push 또는 수동 실행을 기준으로 Docker 이미지를 ECR에 push하고, EC2에서 `deploy.sh`가 idle app container를 띄운 뒤 Nginx upstream을 전환합니다.

---

## 1. CI

파일: `.github/workflows/ci.yml`

트리거:

- `main`, `dev` branch push
- `main`, `dev` target pull request
- PR에서는 `**.md` 변경만 있는 경우 무시

주요 단계:

1. Checkout
2. final newline check
3. JDK 17 setup
4. `docker compose up -d --wait`
5. `./gradlew clean build -Duser.language=ko -Duser.country=KR`
6. `docker compose down -v`

---

## 2. CD

파일: `.github/workflows/cd.yml`

트리거:

- `CI - Continuous Integration` workflow가 `dev` 브랜치 push에서 성공
- `workflow_dispatch` 수동 실행

### 배포 대상과 동시 실행

- 자동 실행은 같은 저장소에서 성공한 `dev` push CI의 `github.event.workflow_run.head_sha`를 사용합니다. 대상 확인 시 GitHub API로 조회한 현재 `dev` SHA와 다르면 이전 CI로 판단해 배포 작업을 건너뜁니다. 이 경우 대상 확인 단계의 notice와 배포 작업의 skipped 상태를 확인합니다.
- 수동 실행은 실행자가 선택한 ref의 `github.sha`를 사용하며 최신 `dev`와 비교하지 않습니다. 기존 `ddl_auto` 입력은 유지됩니다.
- 대상 SHA가 잘못됐거나 브랜치 조회가 실패하면 AWS 인증 전에 중단합니다.
- 자동·수동 빌드와 배포는 같은 `production-deployment` 그룹에서 한 번에 하나만 실행합니다. 진행 중인 작업은 취소하지 않습니다. 대기 중인 작업은 새 요청으로 교체될 수 있으므로 수동 배포 시 대기열도 확인합니다.

### 배포 순서

1. 확정한 SHA를 `IMAGE_TAG`로 설정하고 해당 커밋을 checkout합니다.
2. AWS 인증 후 ECR에 로그인합니다.
3. Docker 이미지를 빌드하고 `IMAGE_TAG`와 `latest` 태그로 ECR에 push합니다.
4. 같은 checkout의 `deploy.sh`, `docker-compose.prod.yml`, `deployment/`을 묶어 EC2의 `~/app`으로 복사합니다.
5. EC2에서 동일한 `IMAGE_TAG`를 사용해 `deploy.sh`를 실행합니다.

---

## 3. 배포 스크립트

파일: `deploy.sh`

핵심 동작:

- `deploy.sh` 실행 필수 환경변수(`AWS_REGION`, `ECR_REGISTRY`, `ECR_REPOSITORY`, `IMAGE_TAG`) 검증
- app 실행 환경변수는 CD workflow가 GitHub Secrets/수동 입력값에서 export하고 Compose가 주입
- `aws`, `docker`, Docker Compose v2 존재 확인
- Nginx upstream 파일 존재 확인
- ECR login
- active/idle color 계산
- Redis 기동 보장
- idle app 이미지 pull 및 container 기동
- `/actuator/health/readiness` readiness 확인
- Nginx active upstream 전환
- readiness 또는 Nginx 전환 실패 시 app/nginx 최근 로그 출력
- drain 후 이전 색상 app 중지

---

## 4. Readiness

운영 app container healthcheck:

```text
curl -fs http://localhost:8080/actuator/health/readiness
```

`application-prod.yml`의 readiness group:

- `readinessState`
- `db`
- `redis`

즉 DB 또는 Redis 연결 문제가 있으면 신규 container가 active upstream으로 전환되지 않습니다.

---

## 5. 롤백/장애 대응

현재 자동 rollback 범위:

- idle app readiness 실패 시 idle container stop 후 배포 실패.
- Nginx 설정 검증 또는 reload 실패 시 upstream 파일을 이전 색상으로 복구.

수동 대응:

- 문제가 된 커밋 revert 후 다시 `dev`에 push.
- 이전 ECR image tag를 알고 있으면 `IMAGE_TAG`를 이전 sha로 지정해 수동 배포.
- upstream만 되돌려야 하면 `active-upstream.{이전색상}.inc`를 `active-upstream.inc`로 복사한 뒤 `nginx -t`와 reload를 수행합니다.
- EC2에서 `docker compose -f docker-compose.prod.yml ps`와 app/nginx logs 확인.

---

## 6. 확인 포인트

| 위치 | 확인 내용 |
|---|---|
| GitHub Actions CI | Gradle build/test 성공 여부 |
| GitHub Actions CD | ECR push, scp, ssh deploy 성공 여부 |
| ECR | sha/latest tag push 여부 |
| EC2 | `docker compose ps`, app logs, nginx logs |
| App | `/actuator/health/readiness` |
| Swagger | `/swagger-ui.html` |

---

## 개선 후보

- 배포 실패 시 GitHub Actions artifact로 compose logs 자동 수집.
- 이전 `IMAGE_TAG`를 자동 기록하는 rollback runbook 보강.
- 운영 `.env`/Secrets 관리 정책 분리.
- HTTPS 인증서 갱신 runbook 추가.
