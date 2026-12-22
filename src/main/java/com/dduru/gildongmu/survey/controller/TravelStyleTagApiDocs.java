package com.dduru.gildongmu.survey.controller;

import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.survey.dto.response.TravelStyleTagListResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Travel Style Tags", description = "여행 스타일 태그 공개 설정")
@SecurityRequirement(name = "JWT")
public interface TravelStyleTagApiDocs {

    @Operation(summary = "내 여행 스타일 태그 조회", description = "숨긴 태그를 포함합니다. 테스트 미완료 시 빈 목록입니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.PROFILE_NOT_FOUND})
    ResponseEntity<ApiResult<TravelStyleTagListResponse>> getMyTags(@Parameter(hidden = true) Long userId);
}
