package com.dduru.gildongmu.officialtheme.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CancelOfficialThemeTicketRequest(@NotNull @Positive Long version) {
}
