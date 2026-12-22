package com.dduru.gildongmu.survey.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record TravelStyleTagVisibilityRequest(
        @NotNull @Schema(description = "공개하려면 true, 숨기려면 false") Boolean isVisible
) {
}
