package com.dduru.gildongmu.admin.user.dto.response;

import com.dduru.gildongmu.survey.domain.Survey;

import java.util.List;

public record AdminSurveyAnswersResponse(
        int rhythmQ1,
        int rhythmQ2,
        int rhythmQ3,
        List<Integer> activityTags,
        int consumptionQ1,
        int consumptionQ2,
        int consumptionQ3,
        int energyQ1,
        int energyQ2,
        int energyQ3,
        int decisionQ1,
        int decisionQ2,
        int decisionQ3,
        int recordStyle
) {
    public static AdminSurveyAnswersResponse from(Survey survey) {
        return new AdminSurveyAnswersResponse(
                survey.getRhythmQ1().getCode(), survey.getRhythmQ2().getCode(), survey.getRhythmQ3().getCode(),
                survey.getActivityTags().stream().map(tag -> tag.getCode()).toList(),
                survey.getConsumptionQ1().getCode(), survey.getConsumptionQ2().getCode(), survey.getConsumptionQ3().getCode(),
                survey.getEnergyQ1().getCode(), survey.getEnergyQ2().getCode(), survey.getEnergyQ3().getCode(),
                survey.getDecisionQ1().getCode(), survey.getDecisionQ2().getCode(), survey.getDecisionQ3().getCode(),
                survey.getRecordStyle().getCode()
        );
    }
}
