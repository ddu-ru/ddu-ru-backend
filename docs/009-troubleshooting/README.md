# 트러블슈팅 / 운영 노트

개발 및 운영 중 발생한 이슈와 해결 과정을 기록합니다.

---

## 목록

- [트러블슈팅 템플릿](./000-template.md)

| 날짜 | 제목 | 작성자 |
|---|---|:---:|
| 2026-10-27 | [MySQL 동시성 정합성 검증](./2026-10-27-mysql-concurrency-verification.md) | shinheekim |
| 2026-12-11 | [슈퍼호스트 티켓 동시 적용 데드락](./2026-12-11-superhost-ticket-deadlock.md) | shinheekim |

---

## 작성 규칙

- `000-template.md`는 작성 양식입니다. 실제 트러블슈팅 문서는 날짜 파일명으로 작성합니다.
- 파일명: `YYYY-MM-DD-{kebab-case-title}.md`
- 제목은 날짜를 앞에 붙여 `# YYYY-MM-DD 이슈 제목` 형식으로 작성.
- 발생 환경(local/dev/prod)을 명시합니다.
- 증상, 원인, 해결, 재발 방지를 분리해서 작성합니다.
- 관련 PR/커밋/로그가 있으면 링크합니다.

---

## 템플릿

- [트러블슈팅 템플릿](./000-template.md)
