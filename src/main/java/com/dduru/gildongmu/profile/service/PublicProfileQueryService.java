package com.dduru.gildongmu.profile.service;

import com.dduru.gildongmu.common.time.TimeProvider;
import com.dduru.gildongmu.post.dto.request.PublicPostListRequest;
import com.dduru.gildongmu.post.dto.response.PublicPostListResponse;
import com.dduru.gildongmu.post.service.PublicPostQueryService;
import com.dduru.gildongmu.profile.dto.response.PublicProfileResponse;
import com.dduru.gildongmu.profile.exception.ProfileNotFoundException;
import com.dduru.gildongmu.profile.utils.ProfileImageResolver;
import com.dduru.gildongmu.recommendation.service.TravelPreferenceService;
import com.dduru.gildongmu.survey.service.TravelStyleTagQueryService;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublicProfileQueryService {

    private final UserRepository userRepository;
    private final ProfileImageResolver imageResolver;
    private final TravelPreferenceService travelPreferenceService;
    private final TimeProvider timeProvider;
    private final TravelStyleTagQueryService tagQueryService;
    private final PublicPostQueryService publicPostQueryService;

    public PublicProfileResponse retrieve(Long viewerId, Long userId) {
        User user = getProfileOwner(userId);
        LocalDate today = timeProvider.today();
        return PublicProfileResponse.of(
                user, imageResolver, today,
                travelPreferenceService.getDestinationPreferences(userId),
                tagQueryService.getVisibleNames(userId, user.getProfile().getAvatar()),
                publicPostQueryService.retrieve(viewerId, userId, PublicPostListRequest.firstPage(), today)
        );
    }

    public PublicPostListResponse retrievePosts(Long viewerId, Long userId, PublicPostListRequest request) {
        getProfileOwner(userId);
        return publicPostQueryService.retrieve(viewerId, userId, request, timeProvider.today());
    }

    private User getProfileOwner(Long userId) {
        User user = userRepository.getWithProfileByIdOrThrow(userId);
        if (user.getProfile() == null) {
            throw new ProfileNotFoundException();
        }
        return user;
    }
}
