package com.dduru.gildongmu.user.controller;

import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.post.dto.request.MyPageLikedPostListRequest;
import com.dduru.gildongmu.post.dto.request.MyPagePostListRequest;
import com.dduru.gildongmu.post.dto.response.MyPageLikedPostListResponse;
import com.dduru.gildongmu.post.dto.response.MyPagePostListResponse;
import com.dduru.gildongmu.recommendation.dto.request.TravelPreferenceUpdateRequest;
import com.dduru.gildongmu.recommendation.dto.response.TravelPreferenceResponse;
import com.dduru.gildongmu.user.dto.response.MyPageOverviewResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;

@Tag(name = "User", description = "사용자 마이페이지 API")
public interface UserApiDocs {

    @Operation(
            summary = "마이페이지 홈 요약 조회",
            description = "마이페이지 홈에 필요한 프로필 표시 정보, 선호 여행지, 여행 가능 날짜, 여행 스타일 요약을 조회합니다. " +
                    "성별, 생년월일, 전화번호는 포함하지 않습니다. 설문 미완료 시 travelStyleSummary는 null입니다.",
            security = @SecurityRequirement(name = "JWT")
    )
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiErrorResponses({
            ErrorCode.UNAUTHORIZED,
            ErrorCode.PROFILE_NOT_FOUND
    })
    ResponseEntity<ApiResult<MyPageOverviewResponse>> retrieveMyPageOverview(
            @Parameter(hidden = true) Long userId
    );

    @Operation(
            summary = "내가 작성한 게시글 목록 조회",
            description = "내가 작성한 게시글 목록을 커서 기반 페이지네이션으로 조회합니다. " +
                    "LATEST는 최신순, OLDEST는 오래된순이며 다음 페이지에서도 같은 정렬값을 전달해야 합니다.",
            security = @SecurityRequirement(name = "JWT")
    )
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiErrorResponses({
            ErrorCode.UNAUTHORIZED
    })
    ResponseEntity<ApiResult<MyPagePostListResponse>> retrieveMyPosts(
            @Parameter(hidden = true) Long userId,
            @Valid @ParameterObject MyPagePostListRequest request
    );

    @Operation(
            summary = "찜한 여행 목록 조회",
            description = "내가 찜한 여행글 목록을 커서 기반 페이지네이션으로 조회합니다. 삭제된 게시글은 제외됩니다.",
            security = @SecurityRequirement(name = "JWT")
    )
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiErrorResponses({
            ErrorCode.UNAUTHORIZED
    })
    ResponseEntity<ApiResult<MyPageLikedPostListResponse>> retrieveMyLikedPosts(
            @Parameter(hidden = true) Long userId,
            @Valid @ParameterObject MyPageLikedPostListRequest request
    );

    @Operation(
            summary = "여행 선호 설정 조회",
            description = "선택된 여행지(국가/도시)를 preferenceRank 오름차순으로 조회하며 여행 가능 날짜 범위를 함께 반환합니다.",
            security = @SecurityRequirement(name = "JWT")
    )
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED})
    ResponseEntity<ApiResult<TravelPreferenceResponse>> getTravelPreferences(
            @Parameter(hidden = true) Long userId
    );

    @Operation(
            summary = "여행 선호 설정 부분 수정",
            description = "생략하거나 null인 목록은 유지하고 전달한 배열만 해당 목록 전체를 교체합니다. " +
                    "destinationPreferences는 최대 3개이며 중복 제거 후 배열 순서대로 순위를 부여합니다. " +
                    "availableDates는 최대 3개이며 조회 시 시작일과 종료일 오름차순으로 반환합니다. " +
                    "국가 선택은 type=COUNTRY와 countryCode, 도시 선택은 type=CITY와 destinationId를 전달합니다. " +
                    "빈 배열은 해당 목록 전체 삭제입니다. 배열 내부의 null 항목은 허용하지 않습니다. 빈 객체는 변경하지 않습니다.",
            requestBody = @RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TravelPreferenceUpdateRequest.class),
                            examples = {
                                    @ExampleObject(name = "COUNTRY", summary = "국가 선택: 일본 (기존 날짜 유지)", value = """
                                            {
                                              "destinationPreferences": [
                                                { "type": "COUNTRY", "countryCode": "JP" }
                                              ]
                                            }
                                            """),
                                    @ExampleObject(name = "CITY", summary = "도시 선택 (기존 날짜 유지)", description = "destinationId는 선호 검색 API에서 받은 실제 도시 ID로 변경하세요.", value = """
                                            {
                                              "destinationPreferences": [
                                                { "type": "CITY", "destinationId": 1 }
                                              ]
                                            }
                                            """)
                            }
                    )
            ),
            security = @SecurityRequirement(name = "JWT")
    )
    @ApiResponse(responseCode = "204", description = "수정 성공")
    @ApiErrorResponses({
            ErrorCode.UNAUTHORIZED,
            ErrorCode.INVALID_INPUT_VALUE,
            ErrorCode.DESTINATION_NOT_FOUND,
            ErrorCode.INVALID_DESTINATION_PREFERENCE,
            ErrorCode.INVALID_AVAILABLE_DATE,
            ErrorCode.DUPLICATE_AVAILABLE_DATE
    })
    ResponseEntity<ApiResult<Void>> updateTravelPreferences(
            @Parameter(hidden = true) Long userId,
            @Valid TravelPreferenceUpdateRequest request
    );

    @Operation(
            summary = "회원탈퇴",
            description = "회원의 개인정보와 인증·알림 데이터를 제거하고 계정을 익명화합니다. " +
                    "작성 콘텐츠와 운영 이력은 '탈퇴한 사용자'로 보존됩니다. " +
                    "진행 중이거나 예정된 여정의 호스트인 경우 먼저 여정을 정리해야 합니다.",
            security = @SecurityRequirement(name = "JWT")
    )
    @ApiResponse(responseCode = "204", description = "탈퇴 성공", content = @Content())
    @ApiErrorResponses({
            ErrorCode.UNAUTHORIZED,
            ErrorCode.USER_WITHDRAWAL_ACTIVE_HOST
    })
    ResponseEntity<ApiResult<Void>> withdraw(@Parameter(hidden = true) Long userId);

}
