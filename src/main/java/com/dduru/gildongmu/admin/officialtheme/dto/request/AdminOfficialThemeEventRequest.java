package com.dduru.gildongmu.admin.officialtheme.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AdminOfficialThemeEventRequest(
        @NotNull(groups = Create.class) @Positive Long destinationId,
        @NotBlank(groups = Create.class) @Size(min = 1, max = 100) String title,
        @NotBlank(groups = Create.class) @Size(min = 1, max = 5000) String description,
        @NotBlank(groups = Create.class) @Size(min = 1, max = 500) String imageUrl,
        @NotBlank(groups = Create.class) @Size(min = 1, max = 255) String meetingLocation,
        @NotNull(groups = Create.class) @Positive Integer capacity,
        @NotNull(groups = Create.class) LocalDateTime applicationOpensAt,
        @NotNull(groups = Create.class) LocalDateTime applicationClosesAt,
        @NotNull(groups = Create.class) LocalDateTime eventStartsAt,
        @NotNull(groups = Create.class) LocalDateTime eventEndsAt
) {
    public AdminOfficialThemeEventRequest {
        title = title == null ? null : title.strip();
        description = description == null ? null : description.strip();
        imageUrl = imageUrl == null ? null : imageUrl.strip();
        meetingLocation = meetingLocation == null ? null : meetingLocation.strip();
    }

    public interface Create {
    }
}
