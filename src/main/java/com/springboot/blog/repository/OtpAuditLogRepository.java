package com.springboot.blog.repository;

import com.springboot.blog.entity.OtpAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpAuditLogRepository extends JpaRepository<OtpAuditLog, Long> {
}
