package com.dduru.gildongmu.admin.avatar.controller;

import com.dduru.gildongmu.admin.avatar.dto.AdminAvatarProfileResponse;
import com.dduru.gildongmu.admin.avatar.dto.AdminAvatarProfileUpdateRequest;
import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.survey.domain.enums.AvatarType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Tag(name = "Admin Avatar Profiles", description = "관리자 아바타 표시 정보 API")
@SecurityRequirement(name = "JWT")
public interface AdminAvatarProfileApiDocs {

    @Operation(summary = "아바타 16종 목록 조회")
    @ApiResponse(responseCode = "200", description = "아바타 목록 조회 성공")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<List<AdminAvatarProfileResponse>>> findAll();

    @Operation(summary = "아바타 상세 조회")
    @ApiResponse(responseCode = "200", description = "아바타 상세 조회 성공")
    @ApiErrorResponses({ErrorCode.AVATAR_PROFILE_NOT_FOUND, ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<AdminAvatarProfileResponse>> findByType(AvatarType avatarType);

    @Operation(summary = "아바타 표시 정보 수정", description = "아바타 타입은 변경할 수 없습니다.")
    @ApiResponse(responseCode = "200", description = "아바타 표시 정보 수정 성공")
    @ApiErrorResponses({ErrorCode.INVALID_INPUT_VALUE, ErrorCode.AVATAR_PROFILE_NOT_FOUND,
            ErrorCode.IMAGE_URL_INVALID_FORMAT, ErrorCode.IMAGE_URL_NOT_ABSOLUTE,
            ErrorCode.IMAGE_URL_INVALID_SCHEME, ErrorCode.IMAGE_URL_NOT_ALLOWED,
            ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<AdminAvatarProfileResponse>> update(
            AvatarType avatarType,
            @Parameter(hidden = true) Long adminUserId,
            AdminAvatarProfileUpdateRequest request
    );
}
