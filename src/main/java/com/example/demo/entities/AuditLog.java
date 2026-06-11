package com.example.demo.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter
    private String username;

    @Getter
    private String action;

    @Getter
    private String targetType;

    @Getter
    private Integer targetId;

    @Getter
    private String message;

    @Getter
    private LocalDateTime createdAt;

    public static AuditLog factory(
            String username,
            String action,
            String targetType,
            Integer targetId,
            String message) {

        var auditLog = new AuditLog();

        auditLog.username = username;
        auditLog.action = action;
        auditLog.targetType = targetType;
        auditLog.targetId = targetId;
        auditLog.message = message;
        auditLog.createdAt = LocalDateTime.now();

        return auditLog;
    }
}