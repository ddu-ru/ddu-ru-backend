package com.dduru.gildongmu.admin.officialtheme.service;

import com.dduru.gildongmu.admin.audit.service.AdminAuditService;
import com.dduru.gildongmu.admin.officialtheme.dto.request.AdminOfficialThemeEventRequest;
import com.dduru.gildongmu.admin.officialtheme.dto.response.AdminOfficialThemeEventResponse;
import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.common.time.TimeProvider;
import com.dduru.gildongmu.common.validation.S3ImageUrlValidator;
import com.dduru.gildongmu.destination.repository.DestinationRepository;
import com.dduru.gildongmu.officialtheme.domain.OfficialThemeEvent;
import com.dduru.gildongmu.officialtheme.domain.OfficialThemeEventDetails;
import com.dduru.gildongmu.officialtheme.exception.OfficialThemeException;
import com.dduru.gildongmu.officialtheme.repository.OfficialThemeEventRepository;
import com.dduru.gildongmu.s3.enums.S3ImageDirectory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminOfficialThemeEventService {

    private static final String AUDIT_TARGET = "OFFICIAL_THEME_EVENT";

    private final OfficialThemeEventRepository eventRepository;
    private final DestinationRepository destinationRepository;
    private final AdminAuditService auditService;
    private final S3ImageUrlValidator imageValidator;
    private final TimeProvider timeProvider;

    public AdminOfficialThemeEventResponse create(Long adminId, AdminOfficialThemeEventRequest request) {
        var destination = destinationRepository.getActiveByIdOrThrow(request.destinationId());
        var details = new OfficialThemeEventDetails(request.title(), request.description(), validateImage(request.imageUrl()),
                request.meetingLocation(), request.capacity(), request.applicationOpensAt(), request.applicationClosesAt(),
                request.eventStartsAt(), request.eventEndsAt());
        var event = eventRepository.save(OfficialThemeEvent.draft(destination, details));
        var response = AdminOfficialThemeEventResponse.from(event);
        auditService.record(adminId, "CREATE", AUDIT_TARGET, event.getId(), null, response);
        return response;
    }

    public AdminOfficialThemeEventResponse update(Long eventId, Long adminId, AdminOfficialThemeEventRequest request) {
        var event = lockEvent(eventId);
        var before = AdminOfficialThemeEventResponse.from(event);
        var current = event.getDetails();
        var destination = request.destinationId() == null ? event.getDestination()
                : destinationRepository.getActiveByIdOrThrow(request.destinationId());
        var details = new OfficialThemeEventDetails(
                Objects.requireNonNullElse(request.title(), current.getTitle()),
                Objects.requireNonNullElse(request.description(), current.getDescription()),
                request.imageUrl() == null ? current.getImageUrl() : validateImage(request.imageUrl()),
                Objects.requireNonNullElse(request.meetingLocation(), current.getMeetingLocation()),
                Objects.requireNonNullElse(request.capacity(), current.getCapacity()),
                Objects.requireNonNullElse(request.applicationOpensAt(), current.getApplicationOpensAt()),
                Objects.requireNonNullElse(request.applicationClosesAt(), current.getApplicationClosesAt()),
                Objects.requireNonNullElse(request.eventStartsAt(), current.getEventStartsAt()),
                Objects.requireNonNullElse(request.eventEndsAt(), current.getEventEndsAt()));
        event.replaceDraft(destination, details);
        var after = AdminOfficialThemeEventResponse.from(event);
        if (!before.equals(after)) {
            auditService.record(adminId, "UPDATE", AUDIT_TARGET, eventId, before, after);
        }
        return after;
    }

    public AdminOfficialThemeEventResponse publish(Long eventId, Long adminId) {
        var event = lockEvent(eventId);
        var before = AdminOfficialThemeEventResponse.from(event);
        if (event.isPublished()) {
            return before;
        }
        destinationRepository.getActiveByIdOrThrow(event.getDestination().getId());
        event.publish(timeProvider.now());
        var after = AdminOfficialThemeEventResponse.from(event);
        auditService.record(adminId, "PUBLISH", AUDIT_TARGET, eventId, before, after);
        return after;
    }

    private OfficialThemeEvent lockEvent(Long eventId) {
        return eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new OfficialThemeException(ErrorCode.OFFICIAL_THEME_EVENT_NOT_FOUND));
    }

    private String validateImage(String url) {
        return imageValidator.validateAndNormalize(url, S3ImageDirectory.POSTS, 500);
    }
}
