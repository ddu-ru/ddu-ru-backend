# 013. 공식 테마 동행 참가권 API

공식 테마 동행은 운영자가 정한 시각에 열리는 무료 선착순 행사입니다. 배너에서 행사 목록을 열고, 로그인한 사용자는 행사 카드에서 참가권을 요청합니다. 사용자에게 신청서 입력을 요구하지 않습니다.

## 조회

기존 홈 응답에는 배너 필드를 추가하지 않습니다. 모바일 앱에서 배너 위치와 로그인 후 복귀 동작을 합의한 뒤 아래 신규 API를 연결합니다.

| API | 응답 |
|---|---|
| `GET /api/v1/official-theme-events/banner` | `visible`, `title`, `imageUrl`, `target`. 신청 마감 전 공개 행사가 있으면 대상은 `OFFICIAL_THEME_EVENTS`이고, 해당 행사 중 목록에서 먼저 보이는 행사의 이미지를 사용합니다. 해당 행사가 없으면 `visible=false`입니다. |
| `GET /api/v1/official-theme-events?page=0` | 공개 행사와 페이징 정보 `content`, `page`, `size`, `totalElements`, `totalPages`, `hasNext`. 페이지당 20개, 신청 시작 시각과 행사 ID의 내림차순입니다. |
| `GET /api/v1/official-theme-events/{eventId}` | 카드 정보 `event`와 행사 소개 `description`. 비공개·누락 행사는 `404`입니다. |

카드에는 행사 ID, 제목, 이미지, 여행지 ID와 도시명, 집결 장소, 행사 시작·종료, 신청 시작·마감, 정원, 잔여석, `applicationStatus`, `myTicket`이 있습니다. 시간은 ISO 8601 형식의 KST 현지 시간입니다. 신청 상태는 `UPCOMING`, `OPEN`, `SOLD_OUT`, `CLOSED`입니다. 로그인한 사용자의 `myTicket.status`가 `CONFIRMED`이면 신청 상태와 관계없이 참가 확정을 먼저 표시합니다. 참가권이 없거나 비로그인 상태이면 `myTicket`은 null입니다.

## 발급과 취소

- `PUT /api/v1/official-theme-events/{eventId}/my-ticket`의 본문은 `{"expectedVersion":0}`입니다. 처음 신청하는 사용자는 `0`을 보내고, 취소 후 재신청은 조회한 `CANCELLED` 참가권의 `version`을 보냅니다. 값은 클라이언트가 카드에서 읽어 전송합니다.
- 처음 발급하거나 취소 후 다시 발급하면 `201`을 반환합니다. 이미 확정된 참가권을 다시 요청하면 같은 참가권으로 `200`을 반환합니다. 응답에는 `ticketId`, `eventId`, `status`, `version`, `issuedAt`, `cancelledAt`이 있습니다. 재발급 시 같은 행의 버전이 증가합니다.
- `DELETE /api/v1/official-theme-events/{eventId}/my-ticket?version=1`로 신청 마감 전에 본인의 참가권을 취소합니다. 같은 버전의 취소 반복은 본문 없이 `204`입니다. 취소한 자리는 다시 열리고 대기열은 제공하지 않습니다.
- 오픈 전 `OFFICIAL_THEME_NOT_OPEN`, 매진 `OFFICIAL_THEME_SOLD_OUT`, 마감 `OFFICIAL_THEME_CLOSED`, 버전 불일치 `OFFICIAL_THEME_TICKET_VERSION_MISMATCH`는 각각 `409`입니다. 버전 불일치 응답을 받으면 목록 또는 상세를 새로 조회합니다.

발급과 취소는 행사 행을 비관적 쓰기 락으로 잠근 뒤 처리합니다. 사용자별 참가권과 확정 인원 변경은 하나의 트랜잭션입니다. MySQL은 행사별 사용자 유일성과 확정 인원 범위를 검증합니다. 신청 시작은 포함하고 마감은 제외합니다. 서버가 좌석을 확정한 순서가 배정 순서입니다.

## 관리자 운영

`/api/v1/admin/official-theme-events`에서 `POST`로 초안을 만들고, `PATCH /{eventId}`로 수정한 뒤 `POST /{eventId}/publish`로 공개합니다. 새 초안에는 `destinationId`, `title`, `description`, `imageUrl`, `meetingLocation`, `capacity`, `applicationOpensAt`, `applicationClosesAt`, `eventStartsAt`, `eventEndsAt`을 입력합니다. 수정 시 빠진 필드와 null은 기존 값을 사용합니다. 공개된 행사는 편집을 막고 중복 공개는 멱등 처리합니다. 여행지는 활성 상태여야 하며 대표 이미지는 기존 게시글 이미지 업로드의 S3 `posts/` 경로를 사용합니다. 관리자 변경은 기존 감사 로그에 저장합니다.

[배포 환경 경합 재현과 지표 확인](../006-operations/006-official-theme-burst.md)
