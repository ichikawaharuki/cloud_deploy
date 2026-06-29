package com.example.demo.services;

import org.springframework.stereotype.Service;

import com.example.demo.entities.AuditLog;
import com.example.demo.repositories.AuditLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditLogService {

  private final AuditLogRepository auditLogRepository;

  public void create(
      String username,
      String action,
      String targetType,
      Integer targetId,
      String message) {

    AuditLog auditLog = AuditLog.factory(
        username,
        action,
        targetType,
        targetId,
        message
    );

    auditLogRepository.save(auditLog);
  }
}