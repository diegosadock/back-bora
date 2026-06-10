CREATE TABLE tbl_refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    public_id BINARY(16) NOT NULL UNIQUE DEFAULT (UUID_TO_BIN(UUID(), TRUE)),

    user_id BIGINT NOT NULL,

    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at DATETIME NOT NULL,
    used_at DATETIME NULL,
    revoked_at DATETIME NULL,

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_refresh_token_user
        FOREIGN KEY (user_id) REFERENCES tbl_users(id)
);

CREATE INDEX idx_refresh_tokens_user_id
    ON tbl_refresh_tokens(user_id);

CREATE INDEX idx_refresh_tokens_token_hash
    ON tbl_refresh_tokens(token_hash);

CREATE INDEX idx_refresh_tokens_expires_at
    ON tbl_refresh_tokens(expires_at);
