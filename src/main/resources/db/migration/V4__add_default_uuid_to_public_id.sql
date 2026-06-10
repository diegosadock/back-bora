-- V4__add_default_uuid_to_public_id.sql
-- Adiciona geração automática de UUID nos campos public_id

ALTER TABLE tbl_users
    MODIFY public_id BINARY(16) NOT NULL UNIQUE DEFAULT (UUID_TO_BIN(UUID(), TRUE));

ALTER TABLE tbl_subjects
    MODIFY public_id BINARY(16) NOT NULL UNIQUE DEFAULT (UUID_TO_BIN(UUID(), TRUE));

ALTER TABLE tbl_study_sessions
    MODIFY public_id BINARY(16) NOT NULL UNIQUE DEFAULT (UUID_TO_BIN(UUID(), TRUE));

ALTER TABLE tbl_study_goals
    MODIFY public_id BINARY(16) NOT NULL UNIQUE DEFAULT (UUID_TO_BIN(UUID(), TRUE));

ALTER TABLE tbl_achievements
    MODIFY public_id BINARY(16) NOT NULL UNIQUE DEFAULT (UUID_TO_BIN(UUID(), TRUE));

ALTER TABLE tbl_user_achievements
    MODIFY public_id BINARY(16) NOT NULL UNIQUE DEFAULT (UUID_TO_BIN(UUID(), TRUE));