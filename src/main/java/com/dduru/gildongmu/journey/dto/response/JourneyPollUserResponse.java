package com.dduru.gildongmu.journey.dto.response;

import com.dduru.gildongmu.profile.utils.ProfileImageResolver;
import com.dduru.gildongmu.user.domain.User;

public record JourneyPollUserResponse(Long userId, String nickname, String profileImageUrl) {
    public static JourneyPollUserResponse from(User user, ProfileImageResolver resolver) {
        return new JourneyPollUserResponse(user.getId(), user.getDisplayName(),
                resolver.resolve(user.getProfile()));
    }
}
