package com.dduru.gildongmu.admin.survey.service;

import com.dduru.gildongmu.admin.survey.dto.AdminSurveyAxis;
import com.dduru.gildongmu.admin.survey.dto.AdminSurveyQuestionResponse;
import com.dduru.gildongmu.survey.domain.SurveyQuestion;
import com.dduru.gildongmu.survey.domain.SurveyQuestionOption;
import com.dduru.gildongmu.survey.repository.SurveyQuestionOptionRepository;
import com.dduru.gildongmu.survey.repository.SurveyQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminSurveyQuestionService {

    private final SurveyQuestionRepository questionRepository;
    private final SurveyQuestionOptionRepository optionRepository;

    public List<AdminSurveyQuestionResponse> findAll() {
        List<SurveyQuestion> questions = questionRepository.findAllByOrderByDisplayOrderAsc();
        List<String> ids = questions.stream().map(SurveyQuestion::getQuestionId).toList();
        Map<String, List<SurveyQuestionOption>> options = ids.isEmpty()
                ? Map.of()
                : optionRepository.findOptionsByQuestionIds(ids).stream()
                .collect(Collectors.groupingBy(option -> option.getQuestion().getQuestionId()));
        return questions.stream().map(question -> toResponse(question, options)).toList();
    }

    private AdminSurveyQuestionResponse toResponse(
            SurveyQuestion question,
            Map<String, List<SurveyQuestionOption>> optionsByQuestion
    ) {
        List<AdminSurveyQuestionResponse.Option> options = optionsByQuestion
                .getOrDefault(question.getQuestionId(), List.of()).stream()
                .map(option -> new AdminSurveyQuestionResponse.Option(
                        option.getDisplayOrder(), option.getCode(), option.getIcon(), option.getImageUrl(), option.getText()))
                .toList();
        return new AdminSurveyQuestionResponse(
                question.getQuestionId(), question.getDisplayOrder(), question.getQuestionText(), question.getImageUrl(),
                question.getType(), question.isRequired(), question.getMinSelect(), question.getMaxSelect(),
                resolveAxis(question.getQuestionId()), options
        );
    }

    private AdminSurveyAxis resolveAxis(String questionId) {
        if (questionId.startsWith("rhythm_")) return AdminSurveyAxis.RHYTHM;
        if (questionId.startsWith("consumption_")) return AdminSurveyAxis.CONSUMPTION;
        if (questionId.startsWith("energy_")) return AdminSurveyAxis.ENERGY;
        if (questionId.startsWith("decision_")) return AdminSurveyAxis.DECISION;
        return null;
    }
}
