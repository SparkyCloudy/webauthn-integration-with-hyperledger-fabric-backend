--liquibase formatted sql

--changeset prajna:001-create-app-users
CREATE TABLE app_users (
    id BINARY(16) PRIMARY KEY,
    username VARCHAR(64) UNIQUE NOT NULL,
    display_name VARCHAR(128) NOT NULL,
    user_handle VARBINARY(64) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);
--rollback DROP TABLE app_users;

--changeset prajna:002-create-webauthn-credentials
CREATE TABLE webauthn_credentials (
    id BINARY(16) PRIMARY KEY,
    app_user_id BINARY(16) NOT NULL,
    credential_id VARBINARY(255) UNIQUE NOT NULL,
    public_key_cose VARBINARY(1024) NOT NULL,
    sign_count BIGINT UNSIGNED NOT NULL DEFAULT 0,
    aaguid VARBINARY(16),
    transports VARCHAR(255),
    uv_initialized BOOLEAN NOT NULL DEFAULT FALSE,
    backed_up BOOLEAN NOT NULL DEFAULT FALSE,
    label VARCHAR(128),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_used_at TIMESTAMP,
    CONSTRAINT fk_cred_user FOREIGN KEY (app_user_id) REFERENCES app_users (
        id
    ) ON DELETE CASCADE
);
CREATE INDEX idx_cred_app_user_id ON webauthn_credentials (app_user_id);
--rollback DROP TABLE webauthn_credentials;

--changeset prajna:003-create-webauthn-challenges
CREATE TABLE webauthn_challenges (
    id BINARY(16) PRIMARY KEY,
    challenge VARBINARY(64) NOT NULL UNIQUE,
    purpose VARCHAR(32) NOT NULL,
    user_handle VARBINARY(64),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    consumed_at TIMESTAMP
);
CREATE INDEX idx_challenge_expires_at ON webauthn_challenges (expires_at);
CREATE INDEX idx_challenge_user_handle ON webauthn_challenges (user_handle);
--rollback DROP TABLE webauthn_challenges;
