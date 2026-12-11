package com.dduru.gildongmu.officialtheme.service;

import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.common.time.TimeProvider;
import com.dduru.gildongmu.officialtheme.domain.OfficialThemeEvent;
import com.dduru.gildongmu.officialtheme.dto.response.*;
import com.dduru.gildongmu.officialtheme.exception.OfficialThemeException;
import com.dduru.gildongmu.officialtheme.repository.OfficialThemeEventRepository;
import com.dduru.gildongmu.officialtheme.repository.OfficialThemeTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.dduru.gildongmu.officialtheme.domain.OfficialThemeEvent.PublicationStatus.PUBLISHED;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OfficialThemeQueryService {

    public static final int PAGE_SIZE = 20;
    private static final Sort LIST_ORDER = Sort.by(Sort.Direction.DESC, "details.applicationOpensAt", "id");

    private final OfficialThemeEventRepository eventRepository;
    private final OfficialThemeTicketRepository ticketRepository;
    private final TimeProvider timeProvider;

    public OfficialThemeBannerResponse banner() {
        return eventRepository.findBannerImage(PUBLISHED, timeProvider.now(), Limit.of(1))
                .map(OfficialThemeBannerResponse::forImage)
                .orElseGet(OfficialThemeBannerResponse::hidden);
    }

    public OfficialThemeEventPage list(int page, Long userId) {
        var events = eventRepository.findByPublicationStatus(PUBLISHED, PageRequest.of(page, PAGE_SIZE, LIST_ORDER));
        var tickets = findTickets(userId, events.stream().map(OfficialThemeEvent::getId).toList());
        var now = timeProvider.now();
        return OfficialThemeEventPage.from(events.map(event ->
                OfficialThemeEventCard.from(event, now, tickets.get(event.getId()))));
    }

    public OfficialThemeEventDetail detail(Long eventId, Long userId) {
        var event = eventRepository.findByIdAndPublicationStatus(eventId, PUBLISHED)
                .orElseThrow(() -> new OfficialThemeException(ErrorCode.OFFICIAL_THEME_EVENT_NOT_FOUND));
        var tickets = findTickets(userId, List.of(eventId));
        return new OfficialThemeEventDetail(
                OfficialThemeEventCard.from(event, timeProvider.now(), tickets.get(eventId)),
                event.getDetails().getDescription());
    }

    private Map<Long, OfficialThemeTicketResponse> findTickets(Long userId, List<Long> eventIds) {
        if (userId == null || eventIds.isEmpty()) {
            return Map.of();
        }
        return ticketRepository.findAllByUserIdAndEventIdIn(userId, eventIds).stream()
                .collect(Collectors.toMap(ticket -> ticket.getEvent().getId(), OfficialThemeTicketResponse::from));
    }
}
