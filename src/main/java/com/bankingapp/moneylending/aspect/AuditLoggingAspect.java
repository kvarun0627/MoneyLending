package com.bankingapp.moneylending.aspect;

import com.bankingapp.moneylending.annotation.Auditable;
import com.bankingapp.moneylending.entity.AuditLog;
import com.bankingapp.moneylending.repository.AuditLogRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

@Aspect
@Component
public class AuditLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditLoggingAspect.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLoggingAspect(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Around("@annotation(auditable)")
    public Object auditMethod(ProceedingJoinPoint joinPoint,
                              Auditable auditable) throws Throwable {
        String action = auditable.action();
        String methodName = joinPoint.getSignature().getName();
        String args = Arrays.toString(joinPoint.getArgs());

        log.info("🔍 AUDIT: {} started — method: {}", action, methodName);

        try {
            Object result = joinPoint.proceed();

            // save successful audit log to DB
            saveAuditLog(action, methodName, args, "SUCCESS", null);
            log.info("✅ AUDIT: {} completed successfully", action);

            return result;

        } catch (Exception e) {
            // save failed audit log to DB
            saveAuditLog(action, methodName, args, "FAILED", e.getMessage());
            log.error("❌ AUDIT: {} failed — {}", action, e.getMessage());
            throw e;
        }
    }

    @Async
    public void saveAuditLog(String action, String methodName, String metadata, String status, String errorMessage)
    {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setAction(action + "_" + status);
            auditLog.setEntityType(methodName);
            auditLog.setMetadata(metadata +
                    (errorMessage != null ? " | Error: " + errorMessage : ""));
            auditLog.setCreatedAt(LocalDateTime.now());
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to save audit log: {}", e.getMessage());
        }
    }
}
