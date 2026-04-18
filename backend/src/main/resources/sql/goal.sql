CREATE TABLE IF NOT EXISTS sys_goal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    content TEXT,
    category VARCHAR(50),
    deadline DATE,
    target_value DOUBLE DEFAULT 0,
    current_value DOUBLE DEFAULT 0,
    unit VARCHAR(20),
    priority INT DEFAULT 1,
    status INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
