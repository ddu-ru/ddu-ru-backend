package com.dduru.gildongmu.survey.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record TravelStyleTagResponse(
        @Schema(description = "여행 스타일 태그 ID") Long tagId,
        @Schema(description = "태그명", example = "도전정신") String name,
        @Schema(description = "타인 프로필 공개 여부") boolean isVisible
) {
}
