package com.dduru.gildongmu.officialtheme.controller;

import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.officialtheme.dto.request.CancelOfficialThemeTicketRequest;
import com.dduru.gildongmu.officialtheme.dto.request.ClaimOfficialThemeTicketRequest;
import com.dduru.gildongmu.officialtheme.dto.request.OfficialThemePageRequest;
import com.dduru.gildongmu.officialtheme.dto.response.OfficialThemeBannerResponse;
import com.dduru.gildongmu.officialtheme.dto.response.OfficialThemeEventDetail;
import com.dduru.gildongmu.officialtheme.dto.response.OfficialThemeEventPage;
import com.dduru.gildongmu.officialtheme.dto.response.OfficialThemeTicketResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;

@Tag(name = "Official Theme Events", description = "공식 테마 동행 및 참가권 API")
public interface OfficialThemeEventApiDocs {

    @Operation(summary = "공식 테마 행사 배너 조회")
    @ApiResponse(responseCode = "200", description = "배너 노출 정보")
    ResponseEntity<ApiResult<OfficialThemeBannerResponse>> banner();

    @Operation(summary = "공개 행사 목록 조회",
            description = "0부터 시작하는 페이지 번호. 페이지당 20개, 신청 시작 시각과 ID의 내림차순.")
    @ApiResponse(responseCode = "200", description = "행사 목록. 로그인 시 본인의 참가권 포함")
    @ApiErrorResponses(ErrorCode.INVALID_INPUT_VALUE)
    ResponseEntity<ApiResult<OfficialThemeEventPage>> list(
            @ParameterObject OfficialThemePageRequest request, @Parameter(hidden = true) Long userId);

    @Operation(summary = "공개 행사 상세 조회")
    @ApiResponse(responseCode = "200", description = "행사 정보. 로그인 시 본인의 참가권 포함")
    @ApiErrorResponses({ErrorCode.INVALID_INPUT_VALUE, ErrorCode.OFFICIAL_THEME_EVENT_NOT_FOUND})
    ResponseEntity<ApiResult<OfficialThemeEventDetail>> detail(Long eventId, @Parameter(hidden = true) Long userId);

    @Operation(summary = "공식 테마 행사 참가권 받기",
            description = "첫 신청의 expectedVersion은 0, 취소 후 다시 신청할 때는 조회한 참가권 버전을 사용합니다.")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "201", description = "신규 발급 또는 재발급")
    @ApiResponse(responseCode = "200", description = "이미 확정된 본인 참가권 반환")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.INVALID_INPUT_VALUE, ErrorCode.OFFICIAL_THEME_EVENT_NOT_FOUND,
            ErrorCode.OFFICIAL_THEME_NOT_OPEN, ErrorCode.OFFICIAL_THEME_SOLD_OUT, ErrorCode.OFFICIAL_THEME_CLOSED,
            ErrorCode.OFFICIAL_THEME_TICKET_VERSION_MISMATCH})
    ResponseEntity<ApiResult<OfficialThemeTicketResponse>> claim(
            Long eventId, @Parameter(hidden = true) Long userId, ClaimOfficialThemeTicketRequest request);

    @Operation(summary = "내 참가권 취소", description = "신청 마감 전에 현재 참가권 버전으로 취소합니다.")
    @SecurityRequirement(name = "JWT")
    @ApiResponse(responseCode = "204", description = "취소 완료 또는 같은 버전의 취소 재호출", content = @Content())
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.INVALID_INPUT_VALUE, ErrorCode.OFFICIAL_THEME_EVENT_NOT_FOUND,
            ErrorCode.OFFICIAL_THEME_TICKET_NOT_FOUND, ErrorCode.OFFICIAL_THEME_CLOSED,
            ErrorCode.OFFICIAL_THEME_TICKET_VERSION_MISMATCH})
    ResponseEntity<ApiResult<Void>> cancel(
            Long eventId, @Parameter(hidden = true) Long userId, @ParameterObject CancelOfficialThemeTicketRequest request);
}
