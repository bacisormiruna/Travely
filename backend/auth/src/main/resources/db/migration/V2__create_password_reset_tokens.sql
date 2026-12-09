CREATE TABLE password_reset_tokens (
                                       id          BIGSERIAL PRIMARY KEY,
                                       user_id     BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                                       token_hash  VARCHAR(64) NOT NULL,
                                       expires_at  TIMESTAMP   NOT NULL,
                                       used_at     TIMESTAMP,
                                       created_at  TIMESTAMP   NOT NULL DEFAULT now(),
                                       CONSTRAINT uk_password_reset_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_password_reset_tokens_user ON password_reset_tokens (user_id);