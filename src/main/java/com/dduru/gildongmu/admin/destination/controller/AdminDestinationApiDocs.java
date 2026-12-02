package com.dduru.gildongmu.admin.destination.controller;

import com.dduru.gildongmu.admin.destination.dto.AdminDestinationListResponse;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationRequest;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationResponse;
import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

@Tag(name = "Admin Destinations", description = "관리자 여행지 기준 데이터 API")
@SecurityRequirement(name = "JWT")
public interface AdminDestinationApiDocs {
    @Operation(summary = "여행지 검색 및 목록 조회")
    ResponseEntity<ApiResult<AdminDestinationListResponse>> findAll(String keyword, Boolean active, Pageable pageable);

    @Operation(summary = "여행지 추가")
    @ApiErrorResponses({ErrorCode.INVALID_INPUT_VALUE, ErrorCode.DUPLICATE_DESTINATION})
    ResponseEntity<ApiResult<AdminDestinationResponse>> create(
            @Parameter(hidden = true) Long adminUserId, AdminDestinationRequest request);

    @Operation(summary = "여행지 정보 수정")
    @ApiErrorResponses({ErrorCode.INVALID_INPUT_VALUE, ErrorCode.DESTINATION_NOT_FOUND, ErrorCode.DUPLICATE_DESTINATION})
    ResponseEntity<ApiResult<AdminDestinationResponse>> update(
            Long destinationId, @Parameter(hidden = true) Long adminUserId, AdminDestinationRequest request);

    @Operation(summary = "여행지 비활성화")
    @ApiErrorResponses({ErrorCode.DESTINATION_NOT_FOUND})
    ResponseEntity<ApiResult<Void>> deactivate(Long destinationId, @Parameter(hidden = true) Long adminUserId);
}
