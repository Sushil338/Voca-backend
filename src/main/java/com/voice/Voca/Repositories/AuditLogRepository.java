package com.voice.Voca.Repositories;

import com.voice.Voca.Models.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {}