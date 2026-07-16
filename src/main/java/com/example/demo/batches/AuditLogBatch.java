package com.example.demo.batches;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.demo.services.AuditLogCleanupBatchService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuditLogBatch {

    private final AuditLogCleanupBatchService
            auditLogCleanupBatchService;

    /**
     * 1年以上前の監査ログを毎日午前3時に削除します。
     */
    @Scheduled(cron = "0 0 3 * * *", zone = "Asia/Tokyo")
    //@Scheduled(cron = "0 * * * * *", zone = "Asia/Tokyo") // テスト用
    public void deleteOldAuditLogs() {
        auditLogCleanupBatchService.deleteOldAuditLogs();
    }
}