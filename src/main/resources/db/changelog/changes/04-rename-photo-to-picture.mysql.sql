-- liquibase formatted sql

-- changeset prajna:005-rename-photo-url-to-picture
ALTER TABLE app_users RENAME COLUMN photo_url TO picture;
-- rollback ALTER TABLE app_users RENAME COLUMN picture TO photo_url;