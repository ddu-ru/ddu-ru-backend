# 014. 사용자 공개 프로필 API

두 API 모두 JWT 인증이 필요합니다. 성공 응답은 HTTP 200이며 `ApiResult.data`에 아래 데이터를 담습니다.

## 프로필 화면

`GET /api/v1/users/{userId}/profile`에서 프로필과 최신 작성글 10건을 함께 조회합니다.
더보기 메뉴의 차단·신고 대상은 응답의 `userId`입니다.

| 필드 | 표시 기준 |
| --- | --- |
| userId, nickname, bio | 대상 사용자 ID, 닉네임, 한 줄 소개 |
| profileImage | 기존 ProfileImageInfo의 type, url, bgColorId |
| ageGroup, gender | 조회일 기준 만 나이의 10년 단위 문자열(예: 20대), 성별. 미설정 시 null |
| joinedYearMonth | 사용자 가입일의 연월(`yyyy.MM`) |
| preferredDestinations | [여행 선호 응답](./010-mypage-api.md)의 destinationPreferences와 같은 형식. 선호 순위순이며 미설정 시 빈 배열 |
| travelStyle | 아바타 표시명 name, 말풍선 description, 공개 태그 tags. 테스트 미완료 시 객체 전체가 null |
| authoredPosts | 아래 작성글 페이지 |

[태그 공개 설정](./015-travel-style-tags.md)에 따라 대상 사용자가 공개한 이름만 아바타 순서대로 반환합니다. 모두 숨기면 `tags`는 빈 배열입니다. 비공개 태그, 태그 ID, 공개 여부, 생년월일 원문, 전화번호, 이메일, 여행 가능 날짜, 티켓 정보는 제공하지 않습니다.

## 작성글 추가 조회

`GET /api/v1/users/{userId}/posts?cursor=101&size=10`은 프로필의 `authoredPosts`와 같은 구조를 반환합니다.
게시글 ID 내림차순으로 삭제되지 않은 글을 조회합니다. 첫 페이지는 cursor를 생략하고 이후에는 직전 nextCursor를 전달합니다. size는 1~50이며 생략하거나 범위를 벗어나면 10으로 보정합니다.

- `totalPostCount`는 커서와 무관한 전체 공개 글 수이며 `size`는 현재 페이지의 글 수입니다.
- `posts`의 각 카드는 id, title, destination(도시명), startDate, endDate, recruitCount, recruitCapacity, photoUrl, displayStatus, viewCount, likeCount, isLiked를 포함합니다. isLiked는 로그인한 조회자 기준입니다.
- displayStatus는 마이페이지와 동일하게 여행 종료 시 TRAVEL_ENDED, 모집 중이며 정원 미달이면 RECRUITING, 그 외에는 RECRUITMENT_CLOSED입니다.
- `hasNext`가 false이면 `nextCursor`는 null입니다. 마지막 페이지의 빈 목록에서도 전체 건수는 유지됩니다.

[차단 정책](./011-user-block.md)에 따라 어느 한쪽이 차단해도 프로필은 조회됩니다. 두 API 모두 작성글은 아래의 글이 없는 상태와 동일하게 표시합니다. 차단 여부는 응답에 포함하지 않습니다.

```json
{
  "totalPostCount": 0,
  "posts": [],
  "nextCursor": null,
  "hasNext": false,
  "size": 0
}
```

## 오류와 검증

| HTTP | errorCode | 조건 |
| --- | --- | --- |
| 401 | UNAUTHORIZED | 미인증 |
| 404 | USER_NOT_FOUND | 대상 미존재 또는 탈퇴 |
| 404 | PROFILE_NOT_FOUND | 활성 사용자의 프로필 미생성 |

`PublicProfileIntegrationTest`에서 인증, 공개 필드, 양방향 차단, 페이징과 OpenAPI 계약을 검증합니다.
