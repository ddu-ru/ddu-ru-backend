# DDU-RU Backend 작업 지침

이 파일은 이 저장소에서 작업하는 Codex 및 자동화 에이전트가 따라야 하는 기본 지침이다. 저장소 전체에 적용한다. 사용자의 명시적 요구사항과 Issue 완료 조건이 최우선이며, 이 문서와 충돌하거나 판단 근거가 부족하면 임의로 범위를 넓히지 말고 확인한다.

## 1. 프로젝트 기준

- Java 17, Spring Boot 3.5, Gradle, JPA/Querydsl, MySQL, Redis를 사용한다.
- 기본 브랜치는 `dev`이고 PR도 특별한 지시가 없으면 `dev`를 대상으로 한다.
- 기능별 패키지 구조와 Controller/Service/Repository 계층을 유지한다.
- 이미 있는 공통 기능과 도메인 규칙을 먼저 찾아 재사용한다. 비슷해 보인다는 이유만으로 새 추상화나 `common` 코드를 만들지 않는다.
- 기존 코드가 이 문서와 다르더라도 새 코드에는 현재 컨벤션을 적용한다. 관련 코드를 수정하는 범위에서만 안전하게 정리하고, 무관한 대규모 리팩터링은 분리한다.

상세 기준은 아래 문서를 source of truth로 사용한다.

- 패키지 구조: `docs/005-architecture/001-package-structure.md`
- 공통 응답·인증·예외: `docs/005-architecture/002-common-foundation.md`
- JPA: `docs/005-architecture/003-jpa.md`
- 검증·정규화: `docs/007-conventions/004-validation.md`
- Swagger: `docs/007-conventions/005-swagger-api-docs.md`
- 시간: `docs/007-conventions/006-time-provider.md`
- Flyway: `docs/006-operations/002-flyway.md`
- Git·PR: `docs/007-conventions/001-team.md`

## 2. 작업 시작 전

1. `git status`로 브랜치와 기존 변경사항을 확인한다. 사용자 변경을 덮어쓰거나 되돌리지 않는다.
2. Issue 본문의 API, 예외, 제한사항, 완료 조건을 읽고 구현 범위를 정리한다.
3. 관련 Controller, ApiDocs, Service, Domain, Repository, DTO, 테스트와 문서를 함께 검색한다.
4. 기존 클라이언트 계약, FK 참조, 캐시, 비동기 이벤트, 보안 설정에 미치는 영향을 확인한다.
5. 스키마 변경이면 현재 최신 migration 번호와 병렬 작업의 번호 충돌 가능성을 확인한다.

요구사항이 불명확해도 되돌리기 쉬운 내부 구현은 합리적으로 진행할 수 있다. API 계약, 데이터 손실, 권한, 결제·알림 같은 외부 부작용, 스키마 의미가 달라지는 판단은 추측하지 않는다.

### 요구사항 추적

- 구현 전에 Issue의 작업 내용, API 명세, 예외 처리, 제한사항, 완료 조건을 각각 체크리스트로 분해한다.
- 각 요구사항마다 이를 충족하는 코드 위치와 검증 테스트를 대응시킨다. 복잡한 작업은 아래 형태의 추적표를 작업 메모나 PR 리뷰 요구사항에 남긴다.

| 요구사항 | 구현 근거 | 테스트 근거 | 상태 |
|---|---|---|---|
| 예: 비활성 여행지는 신규 선택에서 제외 | Service/Repository 필터 | 비활성 데이터 선택 실패 테스트 | 완료/부분/미구현 |

- “API가 존재한다”만으로 완료로 판단하지 않는다. 요청·응답 필드, HTTP status, validation, 인증·인가, 오류 코드, 정렬·페이징, 저장 결과와 부작용까지 원문과 대조한다.
- “테스트가 통과한다”만으로 요구사항 충족을 판단하지 않는다. 요구사항을 직접 검증하는 assertion이 있는지 확인한다.
- 기존 데이터와 동작을 유지하라는 조건은 신규 기능과 같은 수준의 요구사항으로 취급하고 회귀 테스트로 보호한다.
- Issue 문구와 기존 모델이 충돌하면 임의로 축소하거나 다른 필드로 대체하지 않는다. 결정이 필요한 지점을 사용자에게 알리고, 합의된 해석을 코드·테스트·PR에 동일하게 반영한다.
- 완료 전 모든 항목을 `완료`, `부분`, `미구현`, `범위 제외`로 판정한다. 부분 구현이나 범위 제외는 숨기지 말고 이유와 후속 작업을 명시한다.

## 3. 코드 구조와 책임

### Controller와 API 문서

- Controller는 입력 바인딩, `@Valid`, 인증 사용자 주입, Service 호출, `ApiResult` 응답만 담당한다.
- 비즈니스 로직과 예외 변환용 `try-catch`를 Controller에 두지 않는다.
- REST Controller는 같은 패키지의 `*ApiDocs` 인터페이스를 구현한다.
- 성공 응답은 실제 HTTP status와 일치하게 `@ApiResponse`로 명시한다.
  - 조회·수정: `200`
  - 생성: `201`
  - 본문 없음: `204`, `content = @Content()` 포함
- 실제 발생 가능한 `ErrorCode`만 `@ApiErrorResponses`에 포함한다. 인증 API는 `UNAUTHORIZED`, 권한 제한 API는 해당 access denied 오류를 누락하지 않는다.
- `@CurrentUser` 값은 ApiDocs에서 `@Parameter(hidden = true)`로 숨긴다.
- query DTO와 `Pageable`은 `@ParameterObject`를 사용하고 기본 페이징·정렬 조건을 문서와 구현에서 일치시킨다.

### DTO와 검증

- Request와 Response는 각각 `dto/request`, `dto/response`에 둔다. DB 조회용 중간 모델은 `dto/query`를 사용한다.
- 엔티티를 API 응답으로 직접 반환하지 않는다.
- 문자열 입력은 record compact constructor에서 `strip()`으로 정규화한다. `trim()`을 새로 사용하지 않는다.
- 필수 문자열은 `@NotBlank`와 필요한 `@Size`, 선택 값은 의미를 보존한 채 정규화한다. PATCH에서 `null`은 보통 “변경하지 않음”이므로 빈 문자열과 함부로 합치지 않는다.
- 단일 필드 형식은 Jakarta Validation, 필드 간 관계와 핵심 불변식은 Domain이 최종 보장한다.
- 이미지 URL은 Service에서 `S3ImageUrlValidator`와 올바른 `S3ImageDirectory`로 검증한다.

### Service와 Domain

- Service는 트랜잭션 경계, 권한 확인, 조회 및 도메인 호출 순서를 조율한다.
- 단순 문자열 가공이나 핵심 비즈니스 검증을 Service의 private 메서드에 흩뜨리지 않는다. DTO 정규화 또는 Domain 규칙으로 배치한다.
- 읽기 전용 Service/메서드는 `@Transactional(readOnly = true)`를 사용한다.
- 엔티티는 `@Getter`와 `protected` 기본 생성자를 사용하고 public setter를 노출하지 않는다.
- 생성은 의미 있는 정적 팩토리 또는 builder를 사용하고, 변경은 `approve`, `deactivate`, `updateDisplayInfo`처럼 의도를 드러내는 메서드로 수행한다.
- 현재 시간이 정책 판단에 들어가면 `LocalDate.now()`나 `LocalDateTime.now()` 대신 `TimeProvider`를 사용한다. Domain에는 계산된 시간을 인자로 전달한다.
- 멱등성이 요구되는 작업은 재호출 결과와 감사 로그·이벤트의 중복 발생 여부까지 정의한다.

### Repository와 조회

- 단순 ID 조회, `exists`, `count`는 Spring Data JPA 메서드를 우선한다.
- 동적 조건, 다중 join, projection, 복잡한 페이지 조회는 Custom Repository + Querydsl을 사용한다.
- JPA 연관관계는 기본적으로 `LAZY`를 사용한다.
- 목록 API는 N+1을 확인하고 fetch join, projection, batch 조회, 집계 쿼리 중 적합한 방식을 선택한다. 행마다 `count` 쿼리를 반복하지 않는다.
- 페이지 정렬은 결과가 안정적이도록 동률을 해소하는 키를 포함한다.
- 동시성 불변식은 애플리케이션의 사전 검사만 믿지 않는다. 필요하면 DB unique/check constraint 또는 lock을 함께 사용한다.
- 여러 행을 잠글 때는 ID 등 결정적인 순서로 잠가 deadlock 가능성을 낮춘다.

## 4. DB와 Flyway

- 적용된 migration과 `B32__baseline.sql`은 수정하지 않는다. 변경은 다음 `V{번호}__구체적_설명.sql`로 추가한다.
- migration 이름과 커밋 메시지는 “정리/개선”이 아니라 실제 변경을 드러낸다. 예: 컬럼 추가, FK 제거, unique 추가, 상태값 추가.
- 운영 데이터가 있는 테이블에 `NOT NULL` 컬럼을 추가할 때 default, backfill, 단계적 배포를 검토한다.
- 애플리케이션의 중복 사전 검사는 친절한 오류를 위한 것이고, 반드시 지켜야 하는 유일성은 DB `UNIQUE`가 최종 보장한다.
- 인덱스는 실제 조회 조건, join, 정렬 또는 FK 접근 패턴으로 근거를 설명할 수 있을 때만 추가한다. 쓰기 비용과 기존 인덱스의 prefix 중복을 확인한다.
- 삭제·이름 변경·타입 축소처럼 되돌리기 어려운 변경은 참조 코드와 운영 데이터 영향을 먼저 확인한다.
- 엔티티 매핑과 Flyway 스키마를 함께 변경하고, MySQL 전용 문법과 JSON/ENUM/CHECK/INDEX 동작은 MySQL 통합 테스트로 확인한다.

## 5. 예외, 보안, 감사 로그

- 새 비즈니스 실패는 `ErrorCode`와 도메인별 `BusinessException` 하위 클래스로 표현한다.
- 클라이언트가 구분할 필요가 없는 일반 입력 실패는 validation 처리에 맡긴다.
- 권한은 Controller의 파라미터나 요청 body를 신뢰하지 않고 SecurityContext와 DB의 사용자 상태를 기준으로 검증한다.
- 관리자 API는 기존 ADMIN 보안 체계를 사용하고, 일반 사용자 접근 거부 테스트를 포함한다.
- 관리자 변경 기능은 요구사항에 따라 변경자, action, target, 변경 전후 값, 시각을 같은 트랜잭션의 감사 로그로 기록한다.
- 비밀번호, 토큰, 인증 헤더, 전화번호 등 민감 정보는 로그·감사 JSON·테스트 출력에 남기지 않는다.

## 6. 클린 코드 기준

- 이름은 역할과 비즈니스 의미를 드러내고 `data`, `info`, `process`, `handle` 같은 모호한 표현을 불필요하게 사용하지 않는다.
- 메서드는 한 가지 책임을 갖고, 들여쓰기 깊이나 분기가 커지면 의미 단위로 분리한다.
- boolean 인자보다 의미 있는 enum이나 메서드를 우선한다. boolean 필드는 `isActive`, 동작은 `deactivate()`처럼 읽히게 작성한다.
- magic number/string은 정책 의미가 있으면 상수·enum으로 올린다. 단, 한 번만 쓰는 자명한 값까지 추상화하지 않는다.
- 주석은 코드가 무엇을 하는지 반복하지 않고, 제약·호환성·의사결정의 이유를 설명할 때만 쓴다.
- 현재 요구사항에 필요 없는 범용화, 미래 대비 인터페이스, 중복 추상화를 만들지 않는다.
- 기존 공개 API와 저장 데이터의 호환성을 깨는 변경은 명시적 요구가 없으면 피한다.

## 7. 테스트와 검증

변경 위험에 비례해 다음 계층을 선택한다.

- Domain 규칙: 빠른 unit test
- Service 흐름·예외·감사 호출: Mockito unit test
- Controller 바인딩·status·보안·OpenAPI: MockMvc/Spring integration test
- Repository query·JPA 저장·트랜잭션 rollback: `@DataJpaTest`
- Flyway, native query, JSON/ENUM/CHECK, lock/concurrency: `mysqlIntegrationTest`

테스트는 정상 경로만 확인하지 않는다. 대상 없음, 권한 없음, validation 경계값, 중복, 멱등성, rollback, 비활성 데이터 제외 같은 완료 조건을 포함한다.

기본 검증 명령:

```bash
./gradlew test
./gradlew clean build
./gradlew mysqlIntegrationTest
```

- 작은 변경은 관련 테스트부터 실행하고, PR 전에는 최소 `./gradlew clean test` 또는 CI와 동일한 `clean build`를 실행한다.
- 스키마·native SQL·동시성 변경은 `mysqlIntegrationTest`까지 실행한다.
- 테스트 실패를 기존 문제로 단정하지 말고 원인을 확인한다. 테스트를 삭제하거나 assertion을 약화해 통과시키지 않는다.
- `git diff --check`로 공백 오류를 확인한다.

## 8. 문서, 커밋, PR

- API/DB/운영/정책이 바뀌면 관련 `docs/` 문서를 같은 PR에서 갱신한다.
- 브랜치 형식: `feat/#123-description`, `fix/#123-description`, `docs/#123-description`.
- 커밋 형식: `[#123] type(scope): 구체적인 변경 내용`.
- 서로 다른 의도의 변경은 분리한다. 특히 migration은 컬럼·FK·인덱스·제약조건·상태 변경별 의도가 드러나야 한다.
- 커밋 전 staged 파일과 diff를 확인하고, 테스트 결과를 확인한 뒤 커밋한다.
- PR 제목은 `type(scope): 제목`, 대상 브랜치는 `dev`를 사용한다.
- PR 본문은 `.github/PULL_REQUEST_TEMPLATE.md`의 제목과 순서를 그대로 유지한다.
- 체크리스트는 실제 확인한 항목만 체크한다. 테스트 명령과 결과, migration 영향, 호환성 판단, 리뷰 포인트를 본문에 적는다.

## 9. 완료 전 최종 점검

- Issue의 작업 내용, 예외, 제한사항, 완료 조건을 항목별로 다시 읽고 각각 코드와 테스트 근거가 있는가?
- 부분 구현, 임의 해석, 요구사항에 없는 동작 변경이 남아 있지 않은가?
- 새 API의 성공 status, validation, 인증·인가, ErrorCode가 구현과 Swagger에서 일치하는가?
- DTO 정규화와 Domain 불변식이 우회 경로에서도 유지되는가?
- 쿼리 수, N+1, 페이징 정렬, lock 순서, 캐시 무효화를 확인했는가?
- 스키마 변경에 migration, 엔티티 매핑, 운영 데이터 호환성, rollback 판단이 포함되었는가?
- 관련 unit/integration/MySQL 테스트와 `git diff --check`가 통과했는가?
- 문서, 커밋, PR 템플릿이 저장소 컨벤션과 일치하는가?
- 작업 트리에 의도하지 않은 파일이나 사용자 변경이 섞이지 않았는가?
