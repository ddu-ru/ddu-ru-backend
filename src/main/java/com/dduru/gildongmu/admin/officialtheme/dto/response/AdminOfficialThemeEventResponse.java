package com.dduru.gildongmu.admin.officialtheme.dto.response;

import com.dduru.gildongmu.officialtheme.domain.OfficialThemeEvent;

import java.time.LocalDateTime;

public record AdminOfficialThemeEventResponse(
        Long eventId, Long destinationId, String title, String description, String imageUrl,
        String meetingLocation, int capacity, int confirmedCount, LocalDateTime applicationOpensAt,
        LocalDateTime applicationClosesAt, LocalDateTime eventStartsAt, LocalDateTime eventEndsAt,
        OfficialThemeEvent.PublicationStatus publicationStatus
) {
    public static AdminOfficialThemeEventResponse from(OfficialThemeEvent event) {
        var details = event.getDetails();
        return new AdminOfficialThemeEventResponse(event.getId(), event.getDestination().getId(),
                details.getTitle(), details.getDescription(), details.getImageUrl(), details.getMeetingLocation(),
                details.getCapacity(), event.getConfirmedCount(), details.getApplicationOpensAt(),
                details.getApplicationClosesAt(), details.getEventStartsAt(), details.getEventEndsAt(),
                event.getPublicationStatus());
    }
}
