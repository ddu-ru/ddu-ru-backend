package com.dduru.gildongmu.profile.controller;

import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.post.dto.request.PublicPostListRequest;
import com.dduru.gildongmu.post.dto.response.PublicPostListResponse;
import com.dduru.gildongmu.profile.dto.response.PublicProfileResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;

@Tag(name = "Public Profile", description = "사용자 공개 프로필")
@SecurityRequirement(name = "JWT")
public interface PublicProfileApiDocs {

    @Operation(summary = "공개 프로필 조회", description = "작성글 최신 10건을 포함합니다. 차단 관계에서는 프로필만 표시하고 작성글은 0건입니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.USER_NOT_FOUND, ErrorCode.PROFILE_NOT_FOUND})
    ResponseEntity<ApiResult<PublicProfileResponse>> retrieve(
            @Parameter(hidden = true) Long viewerId,
            @Parameter(description = "조회 대상 사용자 ID") Long userId
    );

    @Operation(summary = "공개 프로필 작성글 조회", description = "게시글 ID 내림차순으로 조회합니다. 차단 관계에서는 빈 페이지를 반환합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.USER_NOT_FOUND, ErrorCode.PROFILE_NOT_FOUND})
    ResponseEntity<ApiResult<PublicPostListResponse>> retrievePosts(
            @Parameter(hidden = true) Long viewerId,
            @Parameter(description = "조회 대상 사용자 ID") Long userId,
            @ParameterObject PublicPostListRequest request
    );
}
