package com.dduru.gildongmu.admin.bgcolor.controller;

import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorReorderRequest;
import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorResponse;
import com.dduru.gildongmu.admin.bgcolor.dto.AdminBgColorUpdateRequest;
import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Tag(name = "Admin Background Colors", description = "관리자 배경색 API")
@SecurityRequirement(name = "JWT")
public interface AdminBgColorApiDocs {
    @Operation(summary = "배경색 및 사용 프로필 수 조회")
    @ApiResponse(responseCode = "200", description = "배경색 목록 조회 성공")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<List<AdminBgColorResponse>>> findAll();

    @Operation(summary = "배경색 또는 노출 순서 수정")
    @ApiResponse(responseCode = "200", description = "배경색 수정 성공")
    @ApiErrorResponses({ErrorCode.BG_COLOR_NOT_FOUND, ErrorCode.INVALID_BG_COLOR,
            ErrorCode.DUPLICATE_BG_COLOR, ErrorCode.INVALID_BG_COLOR_ORDER,
            ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<AdminBgColorResponse>> update(
            Long bgColorId, @Parameter(hidden = true) Long adminUserId, AdminBgColorUpdateRequest request);

    @Operation(summary = "배경색 노출 순서 일괄 변경", description = "현재 존재하는 모든 배경색 ID를 원하는 순서대로 전달합니다.")
    @ApiResponse(responseCode = "200", description = "배경색 노출 순서 변경 성공")
    @ApiErrorResponses({ErrorCode.INVALID_BG_COLOR_ORDER, ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<List<AdminBgColorResponse>>> reorder(
            @Parameter(hidden = true) Long adminUserId, AdminBgColorReorderRequest request);
}
