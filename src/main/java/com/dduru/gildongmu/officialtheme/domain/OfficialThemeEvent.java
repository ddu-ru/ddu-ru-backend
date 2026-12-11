package com.dduru.gildongmu.officialtheme.domain;

import com.dduru.gildongmu.common.entity.BaseTimeEntity;
import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.destination.domain.Destination;
import com.dduru.gildongmu.officialtheme.exception.OfficialThemeException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "official_theme_events")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OfficialThemeEvent extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @Embedded
    private OfficialThemeEventDetails details;

    @Column(nullable = false)
    private int confirmedCount;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private PublicationStatus publicationStatus;

    public static OfficialThemeEvent draft(Destination destination, OfficialThemeEventDetails details) {
        OfficialThemeEvent event = new OfficialThemeEvent();
        event.destination = destination;
        event.details = details;
        event.publicationStatus = PublicationStatus.DRAFT;
        return event;
    }

    public void replaceDraft(Destination destination, OfficialThemeEventDetails details) {
        if (isPublished()) {
            throw new OfficialThemeException(ErrorCode.OFFICIAL_THEME_EVENT_PUBLISHED);
        }
        this.destination = destination;
        this.details = details;
    }

    public void publish(LocalDateTime now) {
        if (!details.getApplicationClosesAt().isAfter(now)) {
            throw new OfficialThemeException(ErrorCode.OFFICIAL_THEME_INVALID_SCHEDULE);
        }
        publicationStatus = PublicationStatus.PUBLISHED;
    }

    public boolean isPublished() {
        return publicationStatus == PublicationStatus.PUBLISHED;
    }

    public int remainingSeats() {
        return details.getCapacity() - confirmedCount;
    }

    public ApplicationStatus applicationStatus(LocalDateTime now) {
        if (now.isBefore(details.getApplicationOpensAt())) {
            return ApplicationStatus.UPCOMING;
        }
        if (!now.isBefore(details.getApplicationClosesAt())) {
            return ApplicationStatus.CLOSED;
        }
        return remainingSeats() == 0 ? ApplicationStatus.SOLD_OUT : ApplicationStatus.OPEN;
    }

    public void reserveSeat(LocalDateTime now) {
        switch (applicationStatus(now)) {
            case UPCOMING -> throw new OfficialThemeException(ErrorCode.OFFICIAL_THEME_NOT_OPEN);
            case CLOSED -> throw new OfficialThemeException(ErrorCode.OFFICIAL_THEME_CLOSED);
            case SOLD_OUT -> throw new OfficialThemeException(ErrorCode.OFFICIAL_THEME_SOLD_OUT);
            case OPEN -> confirmedCount++;
        }
    }

    public void releaseSeat(LocalDateTime now) {
        if (!now.isBefore(details.getApplicationClosesAt())) {
            throw new OfficialThemeException(ErrorCode.OFFICIAL_THEME_CLOSED);
        }
        if (confirmedCount <= 0) {
            throw new IllegalStateException("공식 테마 행사에 반환할 확정 좌석이 없습니다.");
        }
        confirmedCount--;
    }

    public enum PublicationStatus {
        DRAFT, PUBLISHED
    }

    public enum ApplicationStatus {
        UPCOMING, OPEN, SOLD_OUT, CLOSED
    }
}
