ALTER TABLE users
        ADD COLUMN totp_secret VARCHAR(255),
        ADD COLUMN totp_enabled BOOLEAN NOT NULL DEFAULT FALSE,
        ADD COLUMN totp_last_used_step BIGINT;

CREATE TABLE recovery_codes (
        id BIGSERIAL PRIMARY KEY,
        user_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
        code_hash VARCHAR(64) NOT NULL,
        used_at TIMESTAMP,
        created_at  TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_recovery_codes_user ON recovery_codes (user_id);

CREATE TABLE mfa_challenges (
        id BIGSERIAL PRIMARY KEY,
        user_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
        token_hash VARCHAR(64) NOT NULL,
        expires_at TIMESTAMP   NOT NULL,
        attempts INTEGER NOT NULL DEFAULT 0,
        completed_at TIMESTAMP,
        created_at TIMESTAMP NOT NULL DEFAULT now(),
        CONSTRAINT uk_mfa_challenge_token_hash UNIQUE (token_hash)
);