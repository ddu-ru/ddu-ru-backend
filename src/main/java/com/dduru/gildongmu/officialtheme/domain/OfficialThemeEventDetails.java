package com.dduru.gildongmu.officialtheme.domain;

import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.officialtheme.exception.OfficialThemeException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OfficialThemeEventDetails {

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 5000)
    private String description;

    @Column(nullable = false, length = 500)
    private String imageUrl;

    @Column(nullable = false, length = 255)
    private String meetingLocation;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private LocalDateTime applicationOpensAt;

    @Column(nullable = false)
    private LocalDateTime applicationClosesAt;

    @Column(nullable = false)
    private LocalDateTime eventStartsAt;

    @Column(nullable = false)
    private LocalDateTime eventEndsAt;

    public OfficialThemeEventDetails(String title, String description, String imageUrl, String meetingLocation,
                                     int capacity, LocalDateTime applicationOpensAt, LocalDateTime applicationClosesAt,
                                     LocalDateTime eventStartsAt, LocalDateTime eventEndsAt) {
        if (capacity <= 0) {
            throw new OfficialThemeException(ErrorCode.INVALID_INPUT_VALUE);
        }
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.meetingLocation = meetingLocation;
        this.capacity = capacity;
        this.applicationOpensAt = applicationOpensAt.truncatedTo(ChronoUnit.MICROS);
        this.applicationClosesAt = applicationClosesAt.truncatedTo(ChronoUnit.MICROS);
        this.eventStartsAt = eventStartsAt.truncatedTo(ChronoUnit.MICROS);
        this.eventEndsAt = eventEndsAt.truncatedTo(ChronoUnit.MICROS);
        if (!this.applicationOpensAt.isBefore(this.applicationClosesAt)
                || !this.applicationClosesAt.isBefore(this.eventStartsAt)
                || !this.eventStartsAt.isBefore(this.eventEndsAt)) {
            throw new OfficialThemeException(ErrorCode.OFFICIAL_THEME_INVALID_SCHEDULE);
        }
    }
}
