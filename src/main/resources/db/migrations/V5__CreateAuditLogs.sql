/*
 * 監査ログを管理する audit_logs テーブルを作成する
 */
CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(100) NOT NULL,
    target_id INT,
    message VARCHAR(255),
    created_at DATETIME NOT NULL
);