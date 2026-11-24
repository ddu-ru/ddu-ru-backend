package com.dduru.gildongmu.user.service;

import com.dduru.gildongmu.auth.service.RefreshTokenService;
import com.dduru.gildongmu.chat.domain.ChatRoom;
import com.dduru.gildongmu.chat.domain.enums.ChatRoomType;
import com.dduru.gildongmu.chat.event.ChatMemberChangeType;
import com.dduru.gildongmu.chat.event.ChatMemberChangedEvent;
import com.dduru.gildongmu.chat.repository.ChatRoomMemberRepository;
import com.dduru.gildongmu.chat.repository.ChatRoomRepository;
import com.dduru.gildongmu.common.exception.InternalServerException;
import com.dduru.gildongmu.common.time.TimeProvider;
import com.dduru.gildongmu.journey.domain.JourneyMember;
import com.dduru.gildongmu.journey.repository.JourneyMemberRepository;
import com.dduru.gildongmu.participation.domain.enums.ParticipationStatus;
import com.dduru.gildongmu.participation.repository.ParticipationRepository;
import com.dduru.gildongmu.post.domain.Post;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.exception.ActiveJourneyHostWithdrawalException;
import com.dduru.gildongmu.user.repository.UserRepository;
import com.dduru.gildongmu.user.repository.UserWithdrawalDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserWithdrawalService {

    private final UserRepository userRepository;
    private final UserWithdrawalDataRepository withdrawalDataRepository;
    private final JourneyMemberRepository journeyMemberRepository;
    private final ParticipationRepository participationRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;
    private final RefreshTokenService refreshTokenService;
    private final TimeProvider timeProvider;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void withdraw(Long userId) {
        User user = userRepository.getByIdWithLockOrThrow(userId);
        if (!user.isActive()) {
            return;
        }

        if (journeyMemberRepository.existsCurrentOrUpcomingActiveHost(userId, timeProvider.today())) {
            throw new ActiveJourneyHostWithdrawalException();
        }

        withdrawalDataRepository.deletePrivateData(userId);
        removeCurrentOrUpcomingMemberships(userId);

        LocalDateTime withdrawnAt = timeProvider.now();
        if (user.getProfile() != null) {
            user.getProfile().anonymize();
        }
        user.withdraw(withdrawnAt);
        deleteRefreshTokenSafely(userId);

        log.info("회원탈퇴 처리 완료 - userId={}", userId);
    }

    private void removeCurrentOrUpcomingMemberships(Long userId) {
        for (JourneyMember member : journeyMemberRepository
                .findCurrentOrUpcomingActiveMembersForWithdrawal(userId, timeProvider.today())) {
            Post post = member.getJourney().getPost();
            member.remove(timeProvider.now());
            participationRepository.findByPostIdAndUserIdAndStatus(
                            post.getId(), userId, ParticipationStatus.APPROVED)
                    .ifPresent(post::decrementRecruitCountIfApproved);
            removeFromGroupChat(member.getJourney().getId(), userId);
        }
    }

    private void removeFromGroupChat(Long journeyId, Long userId) {
        chatRoomRepository.findByJourneyIdAndRoomType(journeyId, ChatRoomType.GROUP)
                .ifPresent(room -> removeMember(room, userId));
    }

    private void removeMember(ChatRoom room, Long userId) {
        chatRoomMemberRepository.findByRoomIdAndUserId(room.getId(), userId)
                .ifPresent(member -> {
                    chatRoomMemberRepository.delete(member);
                    eventPublisher.publishEvent(new ChatMemberChangedEvent(
                            room.getId(), userId, ChatMemberChangeType.MEMBER_REMOVED));
                });
    }

    private void deleteRefreshTokenSafely(Long userId) {
        try {
            refreshTokenService.deleteRefreshToken(userId);
        } catch (InternalServerException e) {
            log.warn("회원탈퇴 중 Refresh token 삭제 실패 - userId={}", userId, e);
        }
    }
}
