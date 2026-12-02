package com.dduru.gildongmu.admin.destination.dto;

import com.dduru.gildongmu.destination.domain.Destination;

public record AdminDestinationResponse(
        Long id,
        String countryCode,
        String countryName,
        String city,
        String imageUrl,
        boolean active
) {
    public static AdminDestinationResponse from(Destination destination) {
        return new AdminDestinationResponse(
                destination.getId(), destination.getCountryCode(), destination.getCountryName(),
                destination.getCity(), destination.getImage(), destination.isActive()
        );
    }
}
