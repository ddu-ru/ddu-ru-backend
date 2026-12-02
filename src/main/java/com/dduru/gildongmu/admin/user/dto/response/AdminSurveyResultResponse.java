package com.dduru.gildongmu.admin.user.dto.response;

import com.dduru.gildongmu.onboarding.domain.enums.SurveyStatus;
import com.dduru.gildongmu.survey.domain.enums.AvatarType;
import com.dduru.gildongmu.survey.domain.enums.ActivityTag;
import com.dduru.gildongmu.survey.domain.enums.RecordStyleType;
import com.dduru.gildongmu.survey.dto.response.TendencyScoreResponse;

import java.time.LocalDate;
import java.util.List;

public record AdminSurveyResultResponse(
        Long userId,
        SurveyStatus surveyStatus,
        boolean completed,
        Result result
) {
    public record Result(
            AdminSurveyAnswersResponse answers,
            TendencyScoreResponse tendencyScores,
            List<ActivityTag> activityTags,
            RecordStyleType recordStyle,
            Avatar avatar,
            LocalDate lastTestedAt
    ) {
    }

    public record Avatar(
            Long id,
            AvatarType avatarType,
            int avatarCode,
            String displayName,
            String imageUrl
    ) {
    }

    public static AdminSurveyResultResponse incomplete(Long userId, SurveyStatus status) {
        return new AdminSurveyResultResponse(userId, status, false, null);
    }
}
