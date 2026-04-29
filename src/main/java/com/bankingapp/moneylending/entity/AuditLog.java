package com.bankingapp.moneylending.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
public class AuditLog
{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String entityType;
    private UUID entityId;
    private String action;

    @Column(columnDefinition = "TEXT")
    private String metadata;

    private LocalDateTime createdAt = LocalDateTime.now();
}
