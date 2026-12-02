package com.dduru.gildongmu.admin.destination.service;

import com.dduru.gildongmu.admin.audit.service.AdminAuditService;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationRequest;
import com.dduru.gildongmu.admin.destination.dto.AdminDestinationResponse;
import com.dduru.gildongmu.common.validation.S3ImageUrlValidator;
import com.dduru.gildongmu.destination.domain.Destination;
import com.dduru.gildongmu.destination.exception.DuplicateDestinationException;
import com.dduru.gildongmu.destination.repository.DestinationRepository;
import com.dduru.gildongmu.s3.enums.S3ImageDirectory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminDestinationServiceTest {

    @Mock DestinationRepository repository;
    @Mock AdminAuditService auditService;
    @Mock S3ImageUrlValidator imageUrlValidator;
    @InjectMocks AdminDestinationService service;

    @Test
    void create_normalizesAndAudits() {
        AdminDestinationRequest request = new AdminDestinationRequest(
                "kr", " 대한민국 ", " 서울 ", "https://bucket/destinations/seoul.png");
        when(repository.existsByCountryCodeIgnoreCaseAndCityIgnoreCase("KR", "서울")).thenReturn(false);
        when(imageUrlValidator.validateAndNormalize(
                "https://bucket/destinations/seoul.png", S3ImageDirectory.DESTINATIONS, 500))
                .thenReturn("https://bucket/destinations/seoul.png");
        when(repository.save(any(Destination.class))).thenAnswer(invocation -> {
            Destination value = invocation.getArgument(0);
            ReflectionTestUtils.setField(value, "id", 1L);
            return value;
        });

        AdminDestinationResponse response = service.create(9L, request);

        assertThat(response.countryCode()).isEqualTo("KR");
        assertThat(response.city()).isEqualTo("서울");
        assertThat(response.imageUrl()).isEqualTo("https://bucket/destinations/seoul.png");
        assertThat(response.active()).isTrue();
        verify(auditService).record(9L, "CREATE", "DESTINATION", 1L, null, response);
    }

    @Test
    void create_rejectsDuplicate() {
        AdminDestinationRequest request = new AdminDestinationRequest("KR", "대한민국", "서울", null);
        when(repository.existsByCountryCodeIgnoreCaseAndCityIgnoreCase("KR", "서울")).thenReturn(true);

        assertThatThrownBy(() -> service.create(9L, request))
                .isInstanceOf(DuplicateDestinationException.class);
    }

    @Test
    void deactivate_isIdempotent() {
        Destination destination = new Destination("KR", "대한민국", "서울", null);
        ReflectionTestUtils.setField(destination, "id", 1L);
        when(repository.getByIdOrThrow(1L)).thenReturn(destination);

        service.deactivate(1L, 9L);
        service.deactivate(1L, 9L);

        assertThat(destination.isActive()).isFalse();
        verify(auditService).record(org.mockito.ArgumentMatchers.eq(9L), org.mockito.ArgumentMatchers.eq("DEACTIVATE"),
                org.mockito.ArgumentMatchers.eq("DESTINATION"), org.mockito.ArgumentMatchers.eq(1L),
                any(), any());
    }
}
