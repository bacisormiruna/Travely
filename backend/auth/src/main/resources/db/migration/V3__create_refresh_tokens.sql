CREATE TABLE refresh_tokens (
                                id          BIGSERIAL PRIMARY KEY,
                                user_id     BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                                token_hash  VARCHAR(64) NOT NULL,
                                expires_at  TIMESTAMP   NOT NULL,
                                revoked_at  TIMESTAMP,
                                created_at  TIMESTAMP   NOT NULL DEFAULT now(),
                                CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_refresh_tokens_user ON refresh_tokens (user_id);