package com.dduru.gildongmu.admin.survey.dto;

import com.dduru.gildongmu.survey.domain.enums.SurveyQuestionType;

import java.util.List;

public record AdminSurveyQuestionResponse(
        String id,
        int displayOrder,
        String questionText,
        String imageUrl,
        SurveyQuestionType type,
        boolean required,
        Integer minSelect,
        Integer maxSelect,
        AdminSurveyAxis axis,
        List<Option> options
) {
    public record Option(int displayOrder, int code, String icon, String imageUrl, String text) {
    }
}
