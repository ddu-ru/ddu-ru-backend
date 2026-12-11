package com.dduru.gildongmu.officialtheme.dto.request;

import jakarta.validation.constraints.PositiveOrZero;

public record OfficialThemePageRequest(@PositiveOrZero Integer page) {
    public OfficialThemePageRequest {
        page = page == null ? 0 : page;
    }
}
