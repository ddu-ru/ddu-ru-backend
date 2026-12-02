package com.dduru.gildongmu.admin.avatar.dto;

import com.dduru.gildongmu.common.util.JsonConverter;
import com.dduru.gildongmu.survey.domain.AvatarProfile;
import com.dduru.gildongmu.survey.domain.enums.AvatarType;

import java.util.List;

public record AdminAvatarProfileResponse(
        Long id,
        AvatarType avatarType,
        int avatarCode,
        String displayName,
        String speechBubbleText,
        String descriptionLine1,
        String descriptionLine2,
        String descriptionLine3,
        String imageUrl,
        List<String> tags
) {
    public static AdminAvatarProfileResponse from(AvatarProfile profile, JsonConverter converter) {
        return new AdminAvatarProfileResponse(
                profile.getId(),
                profile.getAvatarType(),
                profile.getAvatarType().getCode(),
                profile.getDisplayName(),
                profile.getSpeechBubbleText(),
                profile.getDescriptionLine1(),
                profile.getDescriptionLine2(),
                profile.getDescriptionLine3(),
                profile.getImageUrl(),
                converter.convertJsonToList(profile.getTags())
        );
    }
}
