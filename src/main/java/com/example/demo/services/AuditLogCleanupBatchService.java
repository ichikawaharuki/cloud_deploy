package com.example.demo.services;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.repositories.AuditLogRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogCleanupBatchService {

    private final AuditLogRepository auditLogRepository;

    /**
     * 作成日時が1年以上前の監査ログを削除します。
     */
    @Transactional
    public void deleteOldAuditLogs() {

        LocalDateTime cutoffDate =
                LocalDateTime.now().minusYears(1);

        long targetCount =
                auditLogRepository.countByCreatedAtBefore(
                        cutoffDate);

        log.info("====================================");
        log.info("監査ログ削除バッチ開始");
        log.info("削除基準日時 : {}", cutoffDate);
        log.info("削除対象件数 : {}", targetCount);

        if (targetCount == 0) {
            log.info("削除対象の監査ログはありません。");
            log.info("監査ログ削除バッチ終了");
            log.info("====================================");
            return;
        }

        int deletedCount =
                auditLogRepository.deleteOldAuditLogs(
                        cutoffDate);

        log.info("削除件数 : {}", deletedCount);
        log.info("監査ログ削除バッチ終了");
        log.info("====================================");
    }
}