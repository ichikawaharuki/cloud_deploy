CREATE TABLE tasks (
    id int(11) PRIMARY KEY AUTO_INCREMENT,
    title varchar(191) NOT NULL,
    task_status int(11) NOT NULL DEFAULT 0,
    start_time datetime NOT NULL,
    due_time datetime NOT NULL,
    created_at datetime NOT NULL,
    updated_at datetime NOT NULL
);
