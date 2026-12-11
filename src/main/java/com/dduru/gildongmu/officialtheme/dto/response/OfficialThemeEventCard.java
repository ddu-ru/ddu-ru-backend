package com.dduru.gildongmu.officialtheme.dto.response;

import com.dduru.gildongmu.officialtheme.domain.OfficialThemeEvent;

import java.time.LocalDateTime;

public record OfficialThemeEventCard(
        Long eventId, String title, String imageUrl, Long destinationId, String destination,
        String meetingLocation, LocalDateTime eventStartsAt, LocalDateTime eventEndsAt,
        LocalDateTime applicationOpensAt, LocalDateTime applicationClosesAt, int capacity, int remainingSeats,
        OfficialThemeEvent.ApplicationStatus applicationStatus, OfficialThemeTicketResponse myTicket
) {
    public static OfficialThemeEventCard from(OfficialThemeEvent event, LocalDateTime now,
                                              OfficialThemeTicketResponse myTicket) {
        var details = event.getDetails();
        var destination = event.getDestination();
        return new OfficialThemeEventCard(event.getId(), details.getTitle(), details.getImageUrl(), destination.getId(),
                destination.getCity(), details.getMeetingLocation(), details.getEventStartsAt(), details.getEventEndsAt(),
                details.getApplicationOpensAt(), details.getApplicationClosesAt(), details.getCapacity(), event.remainingSeats(),
                event.applicationStatus(now), myTicket);
    }
}
