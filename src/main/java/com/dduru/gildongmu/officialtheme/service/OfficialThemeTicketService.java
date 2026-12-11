package com.dduru.gildongmu.officialtheme.service;

import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.common.time.TimeProvider;
import com.dduru.gildongmu.officialtheme.domain.OfficialThemeEvent;
import com.dduru.gildongmu.officialtheme.domain.OfficialThemeTicket;
import com.dduru.gildongmu.officialtheme.dto.response.OfficialThemeTicketResponse;
import com.dduru.gildongmu.officialtheme.exception.OfficialThemeException;
import com.dduru.gildongmu.officialtheme.repository.OfficialThemeEventRepository;
import com.dduru.gildongmu.officialtheme.repository.OfficialThemeTicketRepository;
import com.dduru.gildongmu.user.domain.User;
import com.dduru.gildongmu.user.domain.enums.UserStatus;
import com.dduru.gildongmu.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
// The ticket lookup must observe the transaction that just released the event lock.
@Transactional(isolation = Isolation.READ_COMMITTED)
public class OfficialThemeTicketService {

    private final OfficialThemeEventRepository eventRepository;
    private final OfficialThemeTicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TimeProvider timeProvider;

    public ClaimResult claim(Long eventId, Long userId, long expectedVersion) {
        var event = lockPublishedEvent(eventId);
        var user = findActiveUser(userId);
        var existing = ticketRepository.findByEventIdAndUserId(eventId, userId);
        if (existing.isPresent() && existing.get().isConfirmed()) {
            return new ClaimResult(OfficialThemeTicketResponse.from(existing.get()), false);
        }
        var now = timeProvider.now();
        if (existing.isPresent()) {
            var ticket = existing.get();
            ticket.validateVersion(expectedVersion);
            event.reserveSeat(now);
            ticket.reissue(now);
            return new ClaimResult(OfficialThemeTicketResponse.from(ticket), true);
        }
        if (expectedVersion != 0) {
            throw new OfficialThemeException(ErrorCode.OFFICIAL_THEME_TICKET_VERSION_MISMATCH);
        }
        event.reserveSeat(now);
        var ticket = ticketRepository.save(OfficialThemeTicket.issue(event, user, now));
        return new ClaimResult(OfficialThemeTicketResponse.from(ticket), true);
    }

    public void cancel(Long eventId, Long userId, long version) {
        var event = lockPublishedEvent(eventId);
        findActiveUser(userId);
        var ticket = ticketRepository.findByEventIdAndUserId(eventId, userId)
                .orElseThrow(() -> new OfficialThemeException(ErrorCode.OFFICIAL_THEME_TICKET_NOT_FOUND));
        ticket.validateVersion(version);
        if (!ticket.isConfirmed()) {
            return;
        }
        var now = timeProvider.now();
        event.releaseSeat(now);
        ticket.cancel(now);
    }

    private OfficialThemeEvent lockPublishedEvent(Long eventId) {
        return eventRepository.findByIdForUpdate(eventId)
                .filter(OfficialThemeEvent::isPublished)
                .orElseThrow(() -> new OfficialThemeException(ErrorCode.OFFICIAL_THEME_EVENT_NOT_FOUND));
    }

    private User findActiveUser(Long userId) {
        return userRepository.findByIdAndStatus(userId, UserStatus.ACTIVE)
                .orElseThrow(() -> new OfficialThemeException(ErrorCode.UNAUTHORIZED));
    }

    public record ClaimResult(OfficialThemeTicketResponse ticket, boolean issued) {
    }
}
