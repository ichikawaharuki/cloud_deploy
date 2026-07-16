/*
 * タスクの変更履歴を保存する task_histories テーブルを作成する
 */
CREATE TABLE IF NOT EXISTS task_histories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    task_id INT NOT NULL,
    field_name VARCHAR(100) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    changed_by VARCHAR(255) NOT NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_task_histories_task
        FOREIGN KEY (task_id)
        REFERENCES tasks(id)
        ON DELETE CASCADE
);