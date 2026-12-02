package com.dduru.gildongmu.admin.destination.controller;

import com.dduru.gildongmu.admin.destination.dto.AdminDestinationListResponse;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationRequest;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationResponse;
import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;

@Tag(name = "Admin Destinations", description = "관리자 여행지 기준 데이터 API")
@SecurityRequirement(name = "JWT")
public interface AdminDestinationApiDocs {
    @Operation(summary = "여행지 검색 및 목록 조회")
    @ApiResponse(responseCode = "200", description = "여행지 목록 조회 성공")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<AdminDestinationListResponse>> findAll(
            String keyword,
            Boolean active,
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable);

    @Operation(summary = "여행지 추가")
    @ApiResponse(responseCode = "201", description = "여행지 추가 성공")
    @ApiErrorResponses({ErrorCode.INVALID_INPUT_VALUE, ErrorCode.DUPLICATE_DESTINATION,
            ErrorCode.IMAGE_URL_INVALID_FORMAT, ErrorCode.IMAGE_URL_NOT_ABSOLUTE,
            ErrorCode.IMAGE_URL_INVALID_SCHEME, ErrorCode.IMAGE_URL_NOT_ALLOWED,
            ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<AdminDestinationResponse>> create(
            @Parameter(hidden = true) Long adminUserId, AdminDestinationRequest request);

    @Operation(summary = "여행지 정보 수정")
    @ApiResponse(responseCode = "200", description = "여행지 정보 수정 성공")
    @ApiErrorResponses({ErrorCode.INVALID_INPUT_VALUE, ErrorCode.DESTINATION_NOT_FOUND,
            ErrorCode.DUPLICATE_DESTINATION, ErrorCode.IMAGE_URL_INVALID_FORMAT,
            ErrorCode.IMAGE_URL_NOT_ABSOLUTE, ErrorCode.IMAGE_URL_INVALID_SCHEME,
            ErrorCode.IMAGE_URL_NOT_ALLOWED, ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<AdminDestinationResponse>> update(
            Long destinationId, @Parameter(hidden = true) Long adminUserId, AdminDestinationRequest request);

    @Operation(summary = "여행지 비활성화")
    @ApiResponse(responseCode = "204", description = "여행지 비활성화 성공", content = @Content())
    @ApiErrorResponses({ErrorCode.DESTINATION_NOT_FOUND, ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<Void>> deactivate(Long destinationId, @Parameter(hidden = true) Long adminUserId);
}
