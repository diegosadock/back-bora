CREATE TABLE tbl_study_groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    public_id BINARY(16) NOT NULL UNIQUE,

    owner_user_id BIGINT NOT NULL,

    name VARCHAR(120) NOT NULL,
    description TEXT,
    visibility VARCHAR(20) NOT NULL,
    invite_code VARCHAR(20) NOT NULL UNIQUE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_study_groups_owner
        FOREIGN KEY (owner_user_id) REFERENCES tbl_users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tbl_group_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    public_id BINARY(16) NOT NULL UNIQUE,

    group_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,

    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,

    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_group_members_group
        FOREIGN KEY (group_id) REFERENCES tbl_study_groups(id) ON DELETE CASCADE,

    CONSTRAINT fk_group_members_user
        FOREIGN KEY (user_id) REFERENCES tbl_users(id) ON DELETE CASCADE,

    CONSTRAINT uq_group_member
        UNIQUE (group_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- We need group_id to be NOT NULL for study sessions. 
-- Since this is an MVP and to avoid migration failures with existing data, we clear existing sessions.
DELETE FROM tbl_study_sessions;

ALTER TABLE tbl_study_sessions
    ADD COLUMN group_id BIGINT NOT NULL AFTER user_id;

ALTER TABLE tbl_study_sessions
    ADD CONSTRAINT fk_study_sessions_group
        FOREIGN KEY (group_id) REFERENCES tbl_study_groups(id) ON DELETE CASCADE;

-- Goals can be personal, so group_id is NULL
ALTER TABLE tbl_study_goals
    ADD COLUMN group_id BIGINT NULL AFTER user_id;

ALTER TABLE tbl_study_goals
    ADD CONSTRAINT fk_study_goals_group
        FOREIGN KEY (group_id) REFERENCES tbl_study_groups(id) ON DELETE CASCADE;

CREATE INDEX idx_study_groups_owner_user_id
    ON tbl_study_groups(owner_user_id);

CREATE INDEX idx_study_groups_invite_code
    ON tbl_study_groups(invite_code);

CREATE INDEX idx_group_members_group_id
    ON tbl_group_members(group_id);

CREATE INDEX idx_group_members_user_id
    ON tbl_group_members(user_id);

CREATE INDEX idx_study_sessions_group_id
    ON tbl_study_sessions(group_id);

CREATE INDEX idx_study_goals_group_id
    ON tbl_study_goals(group_id);
