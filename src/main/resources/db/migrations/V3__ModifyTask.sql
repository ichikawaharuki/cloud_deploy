/*
 * Tasks テーブルに作成したユーザのIDを保持するカラムを追加する
 */
ALTER TABLE tasks
    ADD COLUMN user_id int(11) NOT NULL,
    ADD CONSTRAINT FK_USERS_USERS_ID FOREIGN KEY (user_id)
    REFERENCES users(id) ON UPDATE CASCADE ON DELETE CASCADE
;
