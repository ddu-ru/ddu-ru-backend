package com.dduru.gildongmu.admin.survey.controller;

import com.dduru.gildongmu.admin.survey.dto.AdminSurveyQuestionResponse;
import com.dduru.gildongmu.common.annotation.ApiErrorResponses;
import com.dduru.gildongmu.common.dto.ApiResult;
import com.dduru.gildongmu.common.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.List;

@Tag(name = "Admin Survey Questions", description = "관리자 설문 질문·선택지 조회 API")
@SecurityRequirement(name = "JWT")
public interface AdminSurveyQuestionApiDocs {
    @Operation(summary = "설문 질문·선택지 조회")
    @ApiResponse(responseCode = "200", description = "설문 질문·선택지 조회 성공")
    @ApiErrorResponses({ErrorCode.UNAUTHORIZED, ErrorCode.ACCESS_DENIED})
    ResponseEntity<ApiResult<List<AdminSurveyQuestionResponse>>> findAll();
}
