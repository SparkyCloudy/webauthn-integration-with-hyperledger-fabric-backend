--liquibase formatted sql

--changeset prajna:004-add-photo-url-to-users
ALTER TABLE app_users ADD COLUMN photo_url VARCHAR(512);
--rollback ALTER TABLE app_users DROP COLUMN photo_url;
