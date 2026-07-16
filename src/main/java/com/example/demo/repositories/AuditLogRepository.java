package com.example.demo.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.example.demo.entities.AuditLog;

public interface AuditLogRepository
        extends CrudRepository<AuditLog, Long> {

    List<AuditLog> findAllByOrderByCreatedAtDesc();

    /**
     * 指定日時より前に作成された監査ログの件数を取得します。
     *
     * @param cutoffDate 削除対象の基準日時
     * @return 削除対象件数
     */
    long countByCreatedAtBefore(LocalDateTime cutoffDate);

    /**
     * 指定日時より前に作成された監査ログを削除します。
     *
     * @param cutoffDate 削除対象の基準日時
     * @return 削除件数
     */
    @Modifying
    @Query("""
            DELETE FROM AuditLog auditLog
            WHERE auditLog.createdAt < :cutoffDate
            """)
    int deleteOldAuditLogs(
            @Param("cutoffDate") LocalDateTime cutoffDate);
}