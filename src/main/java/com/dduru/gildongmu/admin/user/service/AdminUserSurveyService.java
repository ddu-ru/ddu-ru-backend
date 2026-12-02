package com.dduru.gildongmu.admin.user.service;

import com.dduru.gildongmu.admin.user.dto.response.AdminSurveyAnswersResponse;
import com.dduru.gildongmu.admin.user.dto.response.AdminSurveyResultResponse;
import com.dduru.gildongmu.auth.exception.UserNotFoundException;
import com.dduru.gildongmu.onboarding.domain.enums.SurveyStatus;
import com.dduru.gildongmu.onboarding.repository.UserOnboardingRepository;
import com.dduru.gildongmu.survey.domain.Survey;
import com.dduru.gildongmu.survey.domain.TravelTendency;
import com.dduru.gildongmu.survey.domain.AvatarProfile;
import com.dduru.gildongmu.survey.dto.response.TendencyScoreResponse;
import com.dduru.gildongmu.survey.exception.SurveyResultNotFoundException;
import com.dduru.gildongmu.survey.repository.AvatarProfileRepository;
import com.dduru.gildongmu.survey.repository.SurveyRepository;
import com.dduru.gildongmu.survey.repository.TravelTendencyRepository;
import com.dduru.gildongmu.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminUserSurveyService {

    private final UserRepository userRepository;
    private final UserOnboardingRepository onboardingRepository;
    private final SurveyRepository surveyRepository;
    private final TravelTendencyRepository tendencyRepository;
    private final AvatarProfileRepository avatarProfileRepository;

    public AdminSurveyResultResponse findByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException();
        }
        SurveyStatus status = onboardingRepository.findByUser_Id(userId)
                .map(onboarding -> onboarding.getSurveyStatus())
                .orElse(SurveyStatus.NOT_STARTED);
        if (status != SurveyStatus.COMPLETED) {
            return AdminSurveyResultResponse.incomplete(userId, status);
        }

        Survey survey = surveyRepository.findByUserId(userId).orElseThrow(SurveyResultNotFoundException::new);
        TravelTendency tendency = tendencyRepository.findByUserId(userId).orElseThrow(SurveyResultNotFoundException::new);
        AvatarProfile avatarProfile = avatarProfileRepository.getByAvatarTypeOrThrow(tendency.getAvatarType());
        AdminSurveyResultResponse.Avatar avatar = new AdminSurveyResultResponse.Avatar(
                avatarProfile.getId(), avatarProfile.getAvatarType(), avatarProfile.getAvatarType().getCode(),
                avatarProfile.getDisplayName(), avatarProfile.getImageUrl());
        LocalDate lastTestedAt = survey.getLastRetestedAt() != null
                ? survey.getLastRetestedAt()
                : survey.getCreatedAt().toLocalDate();

        AdminSurveyResultResponse.Result result = new AdminSurveyResultResponse.Result(
                AdminSurveyAnswersResponse.from(survey),
                new TendencyScoreResponse(
                        tendency.getRhythmScore().doubleValue(), tendency.getEnergyScore().doubleValue(),
                        tendency.getConsumptionScore().doubleValue(), tendency.getDecisionScore().doubleValue()),
                survey.getActivityTags(), survey.getRecordStyle().getStyleType(), avatar, lastTestedAt
        );
        return new AdminSurveyResultResponse(userId, status, true, result);
    }
}
