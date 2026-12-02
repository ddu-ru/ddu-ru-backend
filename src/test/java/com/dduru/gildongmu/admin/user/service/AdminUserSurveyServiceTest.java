package com.dduru.gildongmu.admin.user.service;

import com.dduru.gildongmu.onboarding.domain.UserOnboarding;
import com.dduru.gildongmu.onboarding.domain.enums.SurveyStatus;
import com.dduru.gildongmu.onboarding.repository.UserOnboardingRepository;
import com.dduru.gildongmu.survey.domain.AvatarProfile;
import com.dduru.gildongmu.survey.domain.Survey;
import com.dduru.gildongmu.survey.domain.TravelTendency;
import com.dduru.gildongmu.survey.domain.enums.*;
import com.dduru.gildongmu.survey.repository.AvatarProfileRepository;
import com.dduru.gildongmu.survey.repository.SurveyRepository;
import com.dduru.gildongmu.survey.repository.TravelTendencyRepository;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.domain.enums.OauthType;
import com.dduru.gildongmu.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserSurveyServiceTest {

    @Mock UserRepository userRepository;
    @Mock UserOnboardingRepository onboardingRepository;
    @Mock SurveyRepository surveyRepository;
    @Mock TravelTendencyRepository tendencyRepository;
    @Mock AvatarProfileRepository avatarProfileRepository;
    @InjectMocks AdminUserSurveyService service;

    @Test
    void skippedSurveyReturnsIncompleteWithoutResult() {
        User user = user(1L);
        UserOnboarding onboarding = new UserOnboarding(user);
        onboarding.skipSurvey();
        when(userRepository.existsById(1L)).thenReturn(true);
        when(onboardingRepository.findByUser_Id(1L)).thenReturn(Optional.of(onboarding));

        var response = service.findByUserId(1L);

        assertThat(response.surveyStatus()).isEqualTo(SurveyStatus.SKIPPED);
        assertThat(response.completed()).isFalse();
        assertThat(response.result()).isNull();
    }

    @Test
    void completedSurveyReturnsRawAnswersScoresAndAvatar() {
        User user = user(1L);
        UserOnboarding onboarding = new UserOnboarding(user);
        onboarding.completeSurvey();
        Survey survey = Survey.createSurvey(
                user,
                RhythmQuestion1.PLANNED_ROUTE, RhythmQuestion2.PACK_EARLY, RhythmQuestion3.ROUTE_TIME_SET,
                ConsumptionQuestion1.ADJUST_BUDGET, ConsumptionQuestion2.VALUE_TRANSPORT, ConsumptionQuestion3.VALUE_CHOICE,
                EnergyQuestion1.RELAXED_DAY, EnergyQuestion2.BRUNCH_INSTEAD, EnergyQuestion3.DO_NOTHING_OK,
                DecisionQuestion1.DELEGATE_ROLE, DecisionQuestion2.FOLLOW_OTHERS, DecisionQuestion3.WAIT_AND_SEE,
                RecordStyleQuestion.SHOOT_NOW, List.of(ActivityTag.FOOD, ActivityTag.NATURE));
        ReflectionTestUtils.setField(survey, "createdAt", LocalDateTime.of(2026, 12, 1, 10, 0));
        TravelTendency tendency = TravelTendency.create(user, BigDecimal.ONE, BigDecimal.valueOf(2),
                BigDecimal.valueOf(3), BigDecimal.valueOf(4), AvatarType.TTUR_POGUN);
        AvatarProfile avatar = AvatarProfile.builder()
                .avatarType(AvatarType.TTUR_POGUN).displayName("포근").speechBubbleText("말풍선")
                .descriptionLine1("1").descriptionLine2("2").descriptionLine3("3")
                .imageUrl("https://image").tags("[\"차분\"]").build();
        ReflectionTestUtils.setField(avatar, "id", 10L);

        when(userRepository.existsById(1L)).thenReturn(true);
        when(onboardingRepository.findByUser_Id(1L)).thenReturn(Optional.of(onboarding));
        when(surveyRepository.findByUserId(1L)).thenReturn(Optional.of(survey));
        when(tendencyRepository.findByUserId(1L)).thenReturn(Optional.of(tendency));
        when(avatarProfileRepository.getByAvatarTypeOrThrow(AvatarType.TTUR_POGUN)).thenReturn(avatar);
        var response = service.findByUserId(1L);

        assertThat(response.completed()).isTrue();
        assertThat(response.result().answers().activityTags()).containsExactly(4, 3);
        assertThat(response.result().tendencyScores().decisionScore()).isEqualTo(4.0);
        assertThat(response.result().recordStyle()).isEqualTo(RecordStyleType.B);
        assertThat(response.result().avatar().avatarType()).isEqualTo(AvatarType.TTUR_POGUN);
        assertThat(response.result().lastTestedAt()).isEqualTo(LocalDate.of(2026, 12, 1));
    }

    private User user(Long id) {
        User user = User.builder().email("user@test.com").oauthId("oauth-" + id).oauthType(OauthType.KAKAO).build();
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
