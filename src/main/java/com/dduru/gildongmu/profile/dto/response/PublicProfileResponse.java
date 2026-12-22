package com.dduru.gildongmu.profile.dto.response;

import com.dduru.gildongmu.post.dto.response.PublicPostListResponse;
import com.dduru.gildongmu.profile.domain.Profile;
import com.dduru.gildongmu.profile.domain.enums.Gender;
import com.dduru.gildongmu.profile.utils.AgeGroupCalculator;
import com.dduru.gildongmu.profile.utils.ProfileImageResolver;
import com.dduru.gildongmu.recommendation.dto.response.DestinationPreferenceResponse;
import com.dduru.gildongmu.user.domain.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Schema(description = "공개 프로필")
public record PublicProfileResponse(
        @Schema(description = "차단·신고 대상 사용자 ID")
        Long userId,
        String nickname,
        @Schema(nullable = true)
        String bio,
        ProfileImageInfo profileImage,
        @Schema(example = "20대", nullable = true)
        String ageGroup,
        @Schema(nullable = true)
        Gender gender,
        @Schema(example = "2026.03")
        String joinedYearMonth,
        List<DestinationPreferenceResponse> preferredDestinations,
        @Schema(description = "여행 성향 테스트 미완료 시 null", nullable = true)
        PublicTravelStyleResponse travelStyle,
        PublicPostListResponse authoredPosts
) {
    private static final DateTimeFormatter JOINED_YEAR_MONTH = DateTimeFormatter.ofPattern("yyyy.MM");

    public static PublicProfileResponse of(
            User user,
            ProfileImageResolver imageResolver,
            LocalDate today,
            List<DestinationPreferenceResponse> destinations,
            List<String> visibleTags,
            PublicPostListResponse authoredPosts
    ) {
        Profile profile = user.getProfile();
        return new PublicProfileResponse(
                user.getId(),
                profile.getNickname(),
                profile.getBio(),
                ProfileImageInfo.from(profile, imageResolver),
                AgeGroupCalculator.toAgeGroup(profile.getBirthday(), today),
                profile.getGender(),
                user.getCreatedAt().format(JOINED_YEAR_MONTH),
                destinations,
                PublicTravelStyleResponse.from(profile.getAvatar(), visibleTags),
                authoredPosts
        );
    }
}
