package com.dduru.gildongmu.admin.audit.service;

import com.dduru.gildongmu.admin.audit.domain.AdminAuditLog;
import com.dduru.gildongmu.admin.audit.repository.AdminAuditLogRepository;
import com.dduru.gildongmu.common.exception.ErrorCode;
import com.dduru.gildongmu.common.exception.BusinessException;
import com.dduru.gildongmu.common.time.TimeProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminAuditService {

    private final AdminAuditLogRepository repository;
    private final ObjectMapper objectMapper;
    private final TimeProvider timeProvider;

    public void record(Long actorUserId, String action, String targetType, Long targetId,
                       Object beforeValue, Object afterValue) {
        repository.save(new AdminAuditLog(
                actorUserId,
                action,
                targetType,
                targetId,
                toJson(beforeValue),
                toJson(afterValue),
                timeProvider.now()
        ));
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.JSON_CONVERT_ERROR);
        }
    }
}
