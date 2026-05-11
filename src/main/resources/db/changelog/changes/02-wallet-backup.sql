--liquibase formatted sql

--changeset prajna:004-create-fabric-wallet-backups
CREATE TABLE fabric_wallet_backups (
    id BINARY(16) PRIMARY KEY,
    app_user_id BINARY(16) NOT NULL,
    credential_id VARCHAR(255) NOT NULL,
    enc_priv_key TEXT NOT NULL,
    iv VARCHAR(255) NOT NULL,
    cert TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_wallet_user FOREIGN KEY (app_user_id) REFERENCES app_users (
        id
    ) ON DELETE CASCADE
);
CREATE INDEX idx_wallet_app_user_id ON fabric_wallet_backups (app_user_id);
--rollback DROP TABLE fabric_wallet_backups;
