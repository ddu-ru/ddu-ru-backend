package com.dduru.gildongmu.officialtheme.dto.response;

import com.dduru.gildongmu.officialtheme.domain.OfficialThemeTicket;

import java.time.LocalDateTime;

public record OfficialThemeTicketResponse(
        Long ticketId, Long eventId, OfficialThemeTicket.Status status, long version,
        LocalDateTime issuedAt, LocalDateTime cancelledAt
) {
    public static OfficialThemeTicketResponse from(OfficialThemeTicket ticket) {
        return new OfficialThemeTicketResponse(ticket.getId(), ticket.getEvent().getId(), ticket.getStatus(),
                ticket.getClaimVersion(), ticket.getIssuedAt(), ticket.getCancelledAt());
    }
}
