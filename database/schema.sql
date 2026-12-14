-- Placement Drive Portal: schema
-- Safe to re-run on MySQL and TiDB Cloud: creates the `campushire` database if it is missing.
-- WARNING: drops and re-creates the portal tables, so all data is lost.
CREATE DATABASE IF NOT EXISTS campushire;
USE campushire;

-- Drop child tables before the tables they reference, so no foreign-key switch is needed
-- (TiDB Cloud's SQL Editor may not keep SET FOREIGN_KEY_CHECKS between statements).
DROP TABLE IF EXISTS campushire.sessions;
DROP TABLE IF EXISTS campushire.applications;
DROP TABLE IF EXISTS campushire.drives;
DROP TABLE IF EXISTS campushire.users;

CREATE TABLE campushire.users (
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

CREATE TABLE campushire.drives (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    company      VARCHAR(100)  NOT NULL,
    role_title   VARCHAR(100)  NOT NULL,
    branch       VARCHAR(20)   NOT NULL,       -- eligible branch
    package_lpa  DOUBLE        NOT NULL,
    last_date    DATE          NOT NULL,
    description  VARCHAR(1000),
    PRIMARY KEY (id)
);

CREATE TABLE campushire.applications (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL,
    drive_id    BIGINT      NOT NULL,
    status      VARCHAR(20) NOT NULL,          -- APPLIED or SHORTLISTED
    applied_on  DATE        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_app_status CHECK (status IN ('APPLIED', 'SHORTLISTED')),
    CONSTRAINT uk_app_user_drive UNIQUE (user_id, drive_id),
    CONSTRAINT fk_app_user  FOREIGN KEY (user_id)  REFERENCES campushire.users(id),
    CONSTRAINT fk_app_drive FOREIGN KEY (drive_id) REFERENCES campushire.drives(id)
);

-- Login sessions: the browser keeps only the random token.
-- Every API call sends it, and the server looks up the user (and their role) here.
CREATE TABLE campushire.sessions (
    token       VARCHAR(64) NOT NULL,
    user_id     BIGINT      NOT NULL,
    expires_at  DATETIME    NOT NULL,
    PRIMARY KEY (token),
    CONSTRAINT fk_session_user FOREIGN KEY (user_id) REFERENCES campushire.users(id) ON DELETE CASCADE
);
