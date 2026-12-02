package com.dduru.gildongmu.admin.destination.service;

import com.dduru.gildongmu.admin.audit.service.AdminAuditService;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationListResponse;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationRequest;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationResponse;
import com.dduru.gildongmu.common.validation.S3ImageUrlValidator;
import com.dduru.gildongmu.destination.domain.Destination;
import com.dduru.gildongmu.destination.exception.DuplicateDestinationException;
import com.dduru.gildongmu.destination.repository.DestinationRepository;
import com.dduru.gildongmu.s3.enums.S3ImageDirectory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminDestinationService {

    private final DestinationRepository repository;
    private final AdminAuditService auditService;
    private final S3ImageUrlValidator imageUrlValidator;

    public AdminDestinationListResponse findAll(String keyword, Boolean active, Pageable pageable) {
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.strip() : null;
        return AdminDestinationListResponse.from(repository.searchForAdmin(normalizedKeyword, active, pageable));
    }

    @Transactional
    public AdminDestinationResponse create(Long adminUserId, AdminDestinationRequest request) {
        String countryCode = normalizeCountryCode(request.countryCode());
        String city = request.city().strip();
        validateDuplicate(countryCode, city, null);
        Destination destination = repository.save(new Destination(
                countryCode, request.countryName().strip(), city, normalizeImage(request.imageUrl())
        ));
        AdminDestinationResponse response = AdminDestinationResponse.from(destination);
        auditService.record(adminUserId, "CREATE", "DESTINATION", destination.getId(), null, response);
        return response;
    }

    @Transactional
    public AdminDestinationResponse update(Long destinationId, Long adminUserId, AdminDestinationRequest request) {
        Destination destination = repository.getByIdOrThrow(destinationId);
        AdminDestinationResponse before = AdminDestinationResponse.from(destination);
        String countryCode = normalizeCountryCode(request.countryCode());
        String city = request.city().strip();
        validateDuplicate(countryCode, city, destinationId);
        destination.update(countryCode, request.countryName().strip(), city, normalizeImage(request.imageUrl()));
        AdminDestinationResponse after = AdminDestinationResponse.from(destination);
        auditService.record(adminUserId, "UPDATE", "DESTINATION", destinationId, before, after);
        return after;
    }

    @Transactional
    public void deactivate(Long destinationId, Long adminUserId) {
        Destination destination = repository.getByIdOrThrow(destinationId);
        if (!destination.isActive()) {
            return;
        }
        AdminDestinationResponse before = AdminDestinationResponse.from(destination);
        destination.deactivate();
        auditService.record(adminUserId, "DEACTIVATE", "DESTINATION", destinationId,
                before, AdminDestinationResponse.from(destination));
    }

    private void validateDuplicate(String countryCode, String city, Long excludedId) {
        boolean duplicate = excludedId == null
                ? repository.existsByCountryCodeIgnoreCaseAndCityIgnoreCase(countryCode, city)
                : repository.existsByCountryCodeIgnoreCaseAndCityIgnoreCaseAndIdNot(countryCode, city, excludedId);
        if (duplicate) {
            throw new DuplicateDestinationException();
        }
    }

    private String normalizeCountryCode(String countryCode) {
        return countryCode.strip().toUpperCase(Locale.ROOT);
    }

    private String normalizeImage(String imageUrl) {
        return StringUtils.hasText(imageUrl)
                ? imageUrlValidator.validateAndNormalize(imageUrl, S3ImageDirectory.DESTINATIONS, 500)
                : null;
    }
}
