package com.example.demo.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.example.demo.entities.AuditLog;

public interface AuditLogRepository extends CrudRepository<AuditLog, Long> {

    List<AuditLog> findAllByOrderByCreatedAtDesc();

}