package com.dduru.gildongmu.admin.destination.dto;

import com.dduru.gildongmu.destination.domain.Destination;
import org.springframework.data.domain.Page;

import java.util.List;

public record AdminDestinationListResponse(
        List<AdminDestinationResponse> content,
        long totalElements,
        int totalPages,
        int page,
        int size,
        boolean last
) {
    public static AdminDestinationListResponse from(Page<Destination> result) {
        return new AdminDestinationListResponse(
                result.getContent().stream().map(AdminDestinationResponse::from).toList(),
                result.getTotalElements(), result.getTotalPages(), result.getNumber(), result.getSize(), result.isLast()
        );
    }
}
