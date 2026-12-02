package com.dduru.gildongmu.admin.audit.service;

import com.dduru.gildongmu.admin.audit.repository.AdminAuditLogRepository;
import com.dduru.gildongmu.common.config.QueryDslConfig;
import com.dduru.gildongmu.common.time.TimeProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DataJpaTest
@Import(QueryDslConfig.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class AdminAuditServiceIntegrationTest {

    private static final LocalDateTime RECORDED_AT = LocalDateTime.of(2026, 12, 2, 12, 0);

    @Autowired AdminAuditLogRepository repository;
    @Autowired PlatformTransactionManager transactionManager;

    private AdminAuditService service;
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    void setUp() {
        TimeProvider timeProvider = mock(TimeProvider.class);
        when(timeProvider.now()).thenReturn(RECORDED_AT);
        service = new AdminAuditService(repository, new ObjectMapper(), timeProvider);
        transactionTemplate = new TransactionTemplate(transactionManager);
        repository.deleteAll();
    }

    @Test
    void record_persistsJsonAuditLog() {
        transactionTemplate.executeWithoutResult(status -> service.record(
                9L, "UPDATE", "DESTINATION", 3L,
                Map.of("city", "서울"), Map.of("city", "부산")));

        var saved = repository.findAll().get(0);
        assertThat(saved.getActorUserId()).isEqualTo(9L);
        assertThat(saved.getAction()).isEqualTo("UPDATE");
        assertThat(saved.getTargetType()).isEqualTo("DESTINATION");
        assertThat(saved.getTargetId()).isEqualTo(3L);
        assertThat(saved.getBeforeValue()).contains("서울");
        assertThat(saved.getAfterValue()).contains("부산");
        assertThat(saved.getCreatedAt()).isEqualTo(RECORDED_AT);
    }

    @Test
    void record_rollsBackWithMutationTransaction() {
        long before = repository.count();

        transactionTemplate.executeWithoutResult(status -> {
            service.record(9L, "UPDATE", "BG_COLOR", 1L, null, Map.of("hexCode", "0xFFFFFFFF"));
            status.setRollbackOnly();
        });

        assertThat(repository.count()).isEqualTo(before);
    }
}
