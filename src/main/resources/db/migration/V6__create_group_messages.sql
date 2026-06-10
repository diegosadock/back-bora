-- V6__create_group_messages.sql

CREATE TABLE tbl_group_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    public_id BINARY(16) NOT NULL UNIQUE DEFAULT (UUID_TO_BIN(UUID(), TRUE)),

    group_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,

    content TEXT NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_group_messages_group
        FOREIGN KEY (group_id) REFERENCES tbl_study_groups(id) ON DELETE CASCADE,

    CONSTRAINT fk_group_messages_user
        FOREIGN KEY (user_id) REFERENCES tbl_users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_group_messages_group_id ON tbl_group_messages(group_id);
CREATE INDEX idx_group_messages_user_id ON tbl_group_messages(user_id);
CREATE INDEX idx_group_messages_created_at ON tbl_group_messages(created_at);
