package com.dduru.gildongmu.admin.survey.service;

import com.dduru.gildongmu.survey.domain.SurveyQuestion;
import com.dduru.gildongmu.survey.domain.SurveyQuestionOption;
import com.dduru.gildongmu.survey.domain.enums.SurveyQuestionType;
import com.dduru.gildongmu.survey.repository.SurveyQuestionOptionRepository;
import com.dduru.gildongmu.survey.repository.SurveyQuestionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminSurveyQuestionServiceTest {

    @Mock SurveyQuestionRepository questionRepository;
    @Mock SurveyQuestionOptionRepository optionRepository;
    @InjectMocks AdminSurveyQuestionService service;

    @Test
    void findAll_includesOptionIconAndImageUrl() {
        SurveyQuestion question = SurveyQuestion.createQuestion(
                "rhythm_q1", 1, SurveyQuestionType.SINGLE, true, 1, 1,
                "질문", "https://example.com/question.png");
        SurveyQuestionOption option = SurveyQuestionOption.builder()
                .question(question)
                .displayOrder(1)
                .code(1)
                .icon("✨")
                .imageUrl("https://example.com/option.png")
                .text("선택지")
                .build();
        when(questionRepository.findAllByOrderByDisplayOrderAsc()).thenReturn(List.of(question));
        when(optionRepository.findOptionsByQuestionIds(List.of("rhythm_q1"))).thenReturn(List.of(option));

        var response = service.findAll().get(0);

        assertThat(response.options()).singleElement().satisfies(value -> {
            assertThat(value.icon()).isEqualTo("✨");
            assertThat(value.imageUrl()).isEqualTo("https://example.com/option.png");
        });
    }
}
