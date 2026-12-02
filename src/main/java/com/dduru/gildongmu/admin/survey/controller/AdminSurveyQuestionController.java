package com.dduru.gildongmu.admin.survey.controller;

import com.dduru.gildongmu.admin.survey.dto.AdminSurveyQuestionResponse;
import com.dduru.gildongmu.admin.survey.service.AdminSurveyQuestionService;
import com.dduru.gildongmu.common.dto.ApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/survey-questions")
public class AdminSurveyQuestionController implements AdminSurveyQuestionApiDocs {

    private final AdminSurveyQuestionService service;

    @Override
    @GetMapping
    public ResponseEntity<ApiResult<List<AdminSurveyQuestionResponse>>> findAll() {
        return ResponseEntity.ok(ApiResult.ok(service.findAll()));
    }
}
