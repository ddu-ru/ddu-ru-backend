package com.dduru.gildongmu.profile.service;

import com.dduru.gildongmu.common.time.TimeProvider;
import com.dduru.gildongmu.profile.dto.response.PublicProfileResponse;
import com.dduru.gildongmu.profile.exception.ProfileNotFoundException;
import com.dduru.gildongmu.profile.utils.ProfileImageResolver;
import com.dduru.gildongmu.recommendation.service.TravelPreferenceService;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublicProfileQueryService {

    private final UserRepository userRepository;
    private final ProfileImageResolver imageResolver;
    private final TravelPreferenceService travelPreferenceService;
    private final TimeProvider timeProvider;

    public PublicProfileResponse retrieve(Long userId) {
        User user = getProfileOwner(userId);
        return PublicProfileResponse.of(
                user, imageResolver, timeProvider.today(),
                travelPreferenceService.getDestinationPreferences(userId)
        );
    }

    private User getProfileOwner(Long userId) {
        User user = userRepository.getWithProfileByIdOrThrow(userId);
        if (user.getProfile() == null) {
            throw new ProfileNotFoundException();
        }
        return user;
    }
}
