package com.bankingapp.moneylending.repository;

import com.bankingapp.moneylending.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogRepository  extends JpaRepository<AuditLog, UUID> {}


