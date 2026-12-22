package com.dduru.gildongmu.profile.dto.response;

import com.dduru.gildongmu.survey.domain.AvatarProfile;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record PublicTravelStyleResponse(
        String name,
        String description,
        @Schema(description = "공개된 여행 스타일 태그명. 전체 비공개 시 빈 배열")
        List<String> tags
) {
    public static PublicTravelStyleResponse from(AvatarProfile avatar, List<String> visibleTags) {
        if (avatar == null) {
            return null;
        }
        return new PublicTravelStyleResponse(avatar.getDisplayName(), avatar.getSpeechBubbleText(), visibleTags);
    }
}
