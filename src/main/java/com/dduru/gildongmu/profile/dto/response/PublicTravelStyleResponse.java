package com.dduru.gildongmu.profile.dto.response;

import com.dduru.gildongmu.survey.domain.AvatarProfile;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record PublicTravelStyleResponse(
        String name,
        String description,
        @Schema(description = "공개 태그. 태그별 공개 설정 연동 전까지 빈 배열")
        List<String> tags
) {
    public static PublicTravelStyleResponse from(AvatarProfile avatar) {
        if (avatar == null) {
            return null;
        }
        // #379에서 사용자별 공개 여부를 확인하기 전에는 공통 아바타 태그를 노출하지 않는다.
        return new PublicTravelStyleResponse(avatar.getDisplayName(), avatar.getSpeechBubbleText(), List.of());
    }
}
