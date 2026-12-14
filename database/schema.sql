-- Placement Drive Portal: schema
-- Runs in the existing `campushire` database (same MySQL user as last time).
-- WARNING: drops and re-creates the three portal tables.
USE campushire;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS sessions;
DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS drives;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    name      VARCHAR(100) NOT NULL,
    email     VARCHAR(150) NOT NULL,
    password  VARCHAR(100) NOT NULL,          -- BCrypt hash, never plain text
    branch    VARCHAR(20),                     -- CSE, IT, ECE, MECH (NULL for admin)
    role      VARCHAR(20)  NOT NULL,           -- STUDENT or ADMIN; the server reads it from here on every call
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('STUDENT', 'ADMIN'))
);

CREATE TABLE drives (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    company      VARCHAR(100)  NOT NULL,
    role_title   VARCHAR(100)  NOT NULL,
    branch       VARCHAR(20)   NOT NULL,       -- eligible branch
    package_lpa  DOUBLE        NOT NULL,
    last_date    DATE          NOT NULL,
    description  VARCHAR(1000),
    PRIMARY KEY (id)
);

CREATE TABLE applications (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL,
    drive_id    BIGINT      NOT NULL,
    status      VARCHAR(20) NOT NULL,          -- APPLIED or SHORTLISTED
    applied_on  DATE        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_app_status CHECK (status IN ('APPLIED', 'SHORTLISTED')),
    CONSTRAINT uk_app_user_drive UNIQUE (user_id, drive_id),
    CONSTRAINT fk_app_user  FOREIGN KEY (user_id)  REFERENCES users(id),
    CONSTRAINT fk_app_drive FOREIGN KEY (drive_id) REFERENCES drives(id)
);

-- Login sessions: the browser keeps only the random token.
-- Every API call sends it, and the server looks up the user (and their role) here.
CREATE TABLE sessions (
    token       VARCHAR(64) NOT NULL,
    user_id     BIGINT      NOT NULL,
    expires_at  DATETIME    NOT NULL,
    PRIMARY KEY (token),
    CONSTRAINT fk_session_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
