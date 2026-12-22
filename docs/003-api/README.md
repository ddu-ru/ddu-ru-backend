# API 설계 문서

Swagger보다 상세한 설계 배경, 처리 흐름, 테스트 케이스가 필요한 API 문서를 둡니다.

| 문서 | 한 줄 요약 |
|---|---|
| [채팅 API 클라이언트 구현 가이드](./001-chat-api-client-guide.md) | 모바일 채팅 화면 구현을 위한 API 호출 순서, 렌더링 기준, 미지원 API 정리 |
| [채팅방 목록 실시간 갱신](./002-chat-room-list-realtime.md) | 개인 WebSocket queue 기반 채팅방 목록 UPSERT/REMOVE 이벤트 설계 |
| [채팅 메시지 조회 API](./003-chat-message-retrieve.md) | 커서 기반 메시지 조회, roomInfo, unreadCount 설계 |
| [채팅 읽음 처리 API](./004-chat-read-receipt.md) | lastReadMessageId 갱신, READ 이벤트, unreadCount 연동 설계 |
| [FCM 앱 연동 가이드](./005-fcm-app-integration.md) | FCM 토큰 등록, 갱신, 삭제 클라이언트 연동 기준 |
| [휴대폰 인증 앱 연동 가이드](./006-phone-verification.md) | 인증 만료, 재발송 시각·대기 시간과 앱 카운트다운 |
| [채팅방 알림 설정 API](./006-chat-notification-settings.md) | 방별 메시지 푸시 수신 설정 조회·변경 및 전체 설정 우선순위 |
| [고객센터 FAQ 및 문의 API](./009-customer-support.md) | FAQ 검색, 전체 내 문의 조회·수정, 관리자 답변과 사진 업로드 |
| [마이페이지 API 연동 가이드](./010-mypage-api.md) | 프로필·여행 선호·여행 스타일과 작성글·찜 목록 화면의 응답 계약 |
| [사용자 차단 API](./011-user-block.md) | 차단·해제와 차단 목록 커서 페이지, 서비스 제한 기준 |
| [게시글 공유 및 Android App Link 연동 가이드](./012-post-share-android-app-link.md) | 게시글 공유 URL, Android App Link, Sharesheet와 운영 인증서 설정 |
| [공식 테마 동행 참가권 API](./013-official-theme-events.md) | 배너·공개 행사 조회·선착순 발급 및 취소 |
| [사용자 공개 프로필 API](./014-public-profile.md) | 공개 프로필, 작성글 첫 페이지와 커서 조회 |
| [여행 스타일 태그 공개 설정](./015-travel-style-tags.md) | 내 태그 조회, 공개 여부 변경과 타인 프로필 연동 |

## 작성 기준

- 구현 전 설계 문서는 "권장/계획"과 "현재 구현"을 구분해서 씁니다.
- 구현이 완료되면 DTO, 예외, 테스트 목록을 실제 코드 기준으로 갱신합니다.
- Swagger에 노출되는 계약과 다르면 이 문서를 우선 수정합니다.
- 같은 폴더 안에서는 파일명과 문서 제목에 읽는 순서 숫자를 붙입니다. 예: `003-chat-message-retrieve.md`, `# 003. Chat Message Retrieve API Design`
