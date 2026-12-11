package com.dduru.gildongmu.officialtheme.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ClaimOfficialThemeTicketRequest(@NotNull @PositiveOrZero Long expectedVersion) {
}
