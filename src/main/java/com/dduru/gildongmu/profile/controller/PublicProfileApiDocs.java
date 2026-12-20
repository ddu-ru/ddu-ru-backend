package com.dduru.gildongmu.profile.controller;

import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.profile.dto.response.PublicProfileResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Public Profile", description = "사용자 공개 프로필")
@SecurityRequirement(name = "JWT")
public interface PublicProfileApiDocs {

    @Operation(summary = "공개 프로필 조회", description = "차단 관계에서도 공개 프로필을 조회할 수 있습니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.USER_NOT_FOUND, ErrorCode.PROFILE_NOT_FOUND})
    ResponseEntity<ApiResult<PublicProfileResponse>> retrieve(
            @Parameter(description = "조회 대상 사용자 ID") Long userId
    );
}
