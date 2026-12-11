package com.dduru.gildongmu.admin.officialtheme.controller;

import com.dduru.gildongmu.admin.officialtheme.dto.request.AdminOfficialThemeEventRequest;
import com.dduru.gildongmu.admin.officialtheme.dto.response.AdminOfficialThemeEventResponse;
import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Admin Official Theme Events", description = "공식 테마 행사 관리자 API")
@SecurityRequirement(name = "JWT")
public interface AdminOfficialThemeEventApiDocs {

    @Operation(summary = "공식 테마 행사 초안 생성", description = "요청 본문의 모든 필드를 입력합니다. 시간은 KST입니다.")
    @ApiResponse(responseCode = "201", description = "공식 테마 행사 초안 생성")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED, ErrorCode.INVALID_INPUT_VALUE,
            ErrorCode.DESTINATION_NOT_FOUND, ErrorCode.INACTIVE_DESTINATION, ErrorCode.OFFICIAL_THEME_INVALID_SCHEDULE,
            ErrorCode.IMAGE_URL_INVALID_FORMAT, ErrorCode.IMAGE_URL_NOT_ABSOLUTE, ErrorCode.IMAGE_URL_INVALID_SCHEME,
            ErrorCode.IMAGE_URL_NOT_ALLOWED})
    ResponseEntity<ApiResult<AdminOfficialThemeEventResponse>> create(
            @Parameter(hidden = true) Long adminId, AdminOfficialThemeEventRequest request);

    @Operation(summary = "공식 테마 행사 초안 수정", description = "누락하거나 null로 넘긴 필드는 기존 값을 사용합니다.")
    @ApiResponse(responseCode = "200", description = "공식 테마 행사 초안 수정")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED, ErrorCode.INVALID_INPUT_VALUE,
            ErrorCode.OFFICIAL_THEME_EVENT_NOT_FOUND, ErrorCode.OFFICIAL_THEME_EVENT_PUBLISHED,
            ErrorCode.DESTINATION_NOT_FOUND, ErrorCode.INACTIVE_DESTINATION, ErrorCode.OFFICIAL_THEME_INVALID_SCHEDULE,
            ErrorCode.IMAGE_URL_INVALID_FORMAT, ErrorCode.IMAGE_URL_NOT_ABSOLUTE, ErrorCode.IMAGE_URL_INVALID_SCHEME,
            ErrorCode.IMAGE_URL_NOT_ALLOWED})
    ResponseEntity<ApiResult<AdminOfficialThemeEventResponse>> update(
            Long eventId, @Parameter(hidden = true) Long adminId, AdminOfficialThemeEventRequest request);

    @Operation(summary = "공식 테마 행사 공개")
    @ApiResponse(responseCode = "200", description = "공개된 공식 테마 행사")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED, ErrorCode.INVALID_INPUT_VALUE,
            ErrorCode.OFFICIAL_THEME_EVENT_NOT_FOUND, ErrorCode.INACTIVE_DESTINATION,
            ErrorCode.OFFICIAL_THEME_INVALID_SCHEDULE})
    ResponseEntity<ApiResult<AdminOfficialThemeEventResponse>> publish(Long eventId, @Parameter(hidden = true) Long adminId);
}
