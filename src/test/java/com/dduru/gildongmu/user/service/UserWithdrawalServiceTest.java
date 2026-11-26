package com.dduru.gildongmu.user.service;

import com.dduru.gildongmu.auth.service.RefreshTokenService;
import com.dduru.gildongmu.chat.repository.ChatRoomMemberRepository;
import com.dduru.gildongmu.chat.repository.ChatRoomRepository;
import com.dduru.gildongmu.common.time.TimeProvider;
import com.dduru.gildongmu.journey.repository.JourneyMemberRepository;
import com.dduru.gildongmu.participation.repository.ParticipationRepository;
import com.dduru.gildongmu.profile.domain.Profile;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.domain.enums.OauthType;
import com.dduru.gildongmu.user.domain.enums.UserStatus;
import com.dduru.gildongmu.user.exception.ActiveJourneyHostWithdrawalException;
import com.dduru.gildongmu.user.repository.UserRepository;
import com.dduru.gildongmu.user.repository.UserWithdrawalDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserWithdrawalServiceTest {

    private static final Long USER_ID = 10L;
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 24);
    private static final LocalDateTime NOW = TODAY.atTime(12, 0);

    @Mock UserRepository userRepository;
    @Mock UserWithdrawalDataRepository withdrawalDataRepository;
    @Mock JourneyMemberRepository journeyMemberRepository;
    @Mock ParticipationRepository participationRepository;
    @Mock ChatRoomRepository chatRoomRepository;
    @Mock ChatRoomMemberRepository chatRoomMemberRepository;
    @Mock RefreshTokenService refreshTokenService;
    @Mock TimeProvider timeProvider;
    @Mock ApplicationEventPublisher eventPublisher;

    private UserWithdrawalService service;

    @BeforeEach
    void setUp() {
        service = new UserWithdrawalService(
                userRepository,
                withdrawalDataRepository,
                journeyMemberRepository,
                participationRepository,
                chatRoomRepository,
                chatRoomMemberRepository,
                refreshTokenService,
                timeProvider,
                eventPublisher
        );
        when(timeProvider.today()).thenReturn(TODAY);
    }

    @Test
    void withdrawsAndAnonymizesActiveUser() {
        User user = activeUser();
        when(userRepository.getByIdWithLockOrThrow(USER_ID)).thenReturn(user);
        when(journeyMemberRepository.existsCurrentOrUpcomingActiveHost(USER_ID, TODAY)).thenReturn(false);
        when(journeyMemberRepository.findCurrentOrUpcomingActiveMembersForWithdrawal(USER_ID, TODAY))
                .thenReturn(List.of());
        when(timeProvider.now()).thenReturn(NOW);

        service.withdraw(USER_ID);

        assertThat(user.getStatus()).isEqualTo(UserStatus.WITHDRAWN);
        assertThat(user.getWithdrawnAt()).isEqualTo(NOW);
        assertThat(user.getEmail()).isEqualTo("withdrawn+10@deleted.invalid");
        assertThat(user.getOauthId()).isEqualTo("withdrawn:10");
        assertThat(user.getDisplayName()).isEqualTo("탈퇴한 사용자");
        assertThat(user.getProfile().getNickname()).isNull();
        verify(withdrawalDataRepository).deletePrivateData(USER_ID);
        verify(refreshTokenService).deleteRefreshToken(USER_ID);
    }

    @Test
    void rejectsCurrentOrUpcomingHostWithoutChangingData() {
        User user = activeUser();
        when(userRepository.getByIdWithLockOrThrow(USER_ID)).thenReturn(user);
        when(journeyMemberRepository.existsCurrentOrUpcomingActiveHost(USER_ID, TODAY)).thenReturn(true);

        assertThatThrownBy(() -> service.withdraw(USER_ID))
                .isInstanceOf(ActiveJourneyHostWithdrawalException.class);

        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        verify(withdrawalDataRepository, never()).deletePrivateData(USER_ID);
        verify(refreshTokenService, never()).deleteRefreshToken(USER_ID);
    }

    private User activeUser() {
        User user = User.builder()
                .email("user@example.com")
                .name("홍길동")
                .oauthId("oauth-id")
                .oauthType(OauthType.KAKAO)
                .build();
        ReflectionTestUtils.setField(user, "id", USER_ID);
        Profile profile = new Profile(user);
        profile.updateNickname("여행자");
        ReflectionTestUtils.setField(user, "profile", profile);
        return user;
    }
}
