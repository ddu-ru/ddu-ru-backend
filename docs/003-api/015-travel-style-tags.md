# 015. 여행 스타일 태그 공개 설정

JWT 인증이 필요합니다. 사용자 ID는 인증 정보에서 가져옵니다. 기존 사용자와 신규 사용자의 태그는 기본적으로 모두 공개됩니다.

## 내 태그 조회

`GET /api/v1/users/me/travel-style-tags`는 현재 여행 성향에 속한 태그를 숨김 여부와 함께 반환합니다. 성향 테스트를 완료하지 않았다면 `data.tags`는 빈 배열입니다.

```json
{
  "status": 200,
  "data": {
    "tags": [
      {"tagId": 11, "name": "열정적", "isVisible": true},
      {"tagId": 12, "name": "도전정신", "isVisible": false},
      {"tagId": 13, "name": "적극적", "isVisible": true}
    ]
  }
}
```

태그 ID는 예시입니다. 클라이언트는 조회한 ID를 사용합니다. 본인 마이페이지 요약과 설문 결과에는 계속 전체 태그가 표시됩니다.

## 공개 여부 변경

`PATCH /api/v1/users/me/travel-style-tags/{tagId}`에 원하는 상태를 JSON으로 전달합니다. 아래 예시에서 12번을 다시 공개합니다.

```json
{"isVisible": true}
```

성공 시 HTTP 200으로 변경된 항목을 반환합니다. 같은 상태를 반복 요청해도 결과가 같습니다.

```json
{"status": 200, "data": {"tagId": 12, "name": "도전정신", "isVisible": true}}
```

| HTTP | errorCode | 조건 |
| --- | --- | --- |
| 400 | INVALID_INPUT_VALUE | isVisible 누락, null 또는 해석할 수 없는 입력 |
| 401 | UNAUTHORIZED | 인증 필요 |
| 404 | PROFILE_NOT_FOUND | 프로필 미생성 |
| 404 | USER_NOT_FOUND | 변경할 사용자가 존재하지 않음 |
| 404 | TRAVEL_STYLE_TAG_NOT_FOUND | 없는 태그 또는 현재 성향에 포함되지 않는 태그 |

재테스트 또는 관리자 수정 후 이전 태그로 요청해 404가 반환되면 내 태그 목록을 다시 조회합니다.

## 공개 프로필 연동

[공개 프로필](./014-public-profile.md)의 `travelStyle.tags`에는 대상 사용자가 공개한 이름만 포함합니다. 위 첫 조회 예시에서는 `["열정적", "적극적"]`입니다. 차단 중에도 동일한 필터를 사용합니다. 전체 숨김 시 이름과 설명은 유지하고 태그만 빈 배열로 반환합니다. 성향 테스트 미완료 시 `travelStyle`은 null입니다.

- 현재 프로필에 연결된 아바타의 JSON 순서대로 표시합니다. 앞뒤 공백을 제거하고 중복 이름은 처음 한 번만 표시합니다.
- 같은 이름은 아바타 간 같은 ID를 사용합니다. 재테스트 후 사라진 태그는 표시하지 않으며 다시 등장하면 이전 설정을 복원합니다.
- 관리자가 이름을 변경하면 새 이름의 공개 설정을 따릅니다. 처음 등록된 이름은 기본 공개입니다. 위치 변경은 설정에 영향을 주지 않습니다.
- 사용자별 설정은 공통 아바타 캐시에 저장하지 않습니다. 회원 탈퇴 시 해당 사용자의 숨김 관계를 제거합니다.

## 저장 및 배포

V50은 `travel_style_tags`를 만들고 기존 `avatar_profiles.tags`에서 중복을 제거한 이름을 등록합니다. V51은 `user_hidden_travel_style_tags`를 추가합니다. 사용자와 태그의 조합은 유일하며 숨긴 경우에만 행을 저장합니다. 기존 JSON과 설문 응답은 유지합니다.

운영 배포 시 Flyway를 먼저 적용합니다. 버전이 혼재하는 동안에는 기존 서버에서 아바타 태그를 수정하지 않도록 합니다. 배포 후 관리자 API는 같은 트랜잭션에서 새 이름을 등록합니다. 로컬 dev에서는 Flyway가 꺼져 있어 시작 시 누락된 이름을 보충합니다. 롤백 시 기존 앱은 새 테이블을 사용하지 않으므로 두 테이블과 사용자 설정을 보존합니다.

검증은 `TravelStyleTagApiIntegrationTest`, `PublicProfileIntegrationTest`, `TravelStyleTagMySqlIntegrationTest`에서 수행합니다.
