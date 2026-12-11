package com.dduru.gildongmu.officialtheme.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record OfficialThemeEventPage(List<OfficialThemeEventCard> content, int page, int size,
                                     long totalElements, int totalPages, boolean hasNext) {
    public static OfficialThemeEventPage from(Page<OfficialThemeEventCard> page) {
        return new OfficialThemeEventPage(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.hasNext());
    }
}
