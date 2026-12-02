package com.dduru.gildongmu.admin.audit.repository;

import com.dduru.gildongmu.admin.audit.domain.AdminAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminAuditLogRepository extends JpaRepository<AdminAuditLog, Long> {
}
