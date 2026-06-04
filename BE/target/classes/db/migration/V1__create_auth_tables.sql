-- =============================================================================
-- Peer-to-peer Skill Exchange Platform - Auth Schema Migration
-- Database: PostgreSQL
-- Version: V1
-- =============================================================================

-- ---------------------------------------------------------------------------
-- Table: roles
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS roles (
    role_id     BIGSERIAL PRIMARY KEY,
    role_name   VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255),
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Seed default roles
INSERT INTO roles (role_name, description, active) VALUES
    ('ADMIN',   'System Administrator', TRUE),
    ('TEACHER', 'Teacher',              TRUE),
    ('STUDENT', 'Student',              TRUE)
ON CONFLICT (role_name) DO NOTHING;

-- ---------------------------------------------------------------------------
-- Table: users
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_name      VARCHAR(100) NOT NULL,
    gender         VARCHAR(10),
    email          VARCHAR(100) NOT NULL UNIQUE,
    password_hash  VARCHAR(255),
    google_id      VARCHAR(255) UNIQUE,
    auth_provider  VARCHAR(20),
    phone_number   VARCHAR(20),
    date_of_birth  DATE,
    role_id        BIGINT       NOT NULL REFERENCES roles(role_id),
    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,
    email_verified BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for users table
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role_id ON users(role_id);
CREATE INDEX IF NOT EXISTS idx_users_google_id ON users(google_id);
CREATE INDEX IF NOT EXISTS idx_users_is_active ON users(is_active);

-- ---------------------------------------------------------------------------
-- ERD (ASCII):
--
-- roles (1) ----< users (N)
--   role_id (PK)    user_id (PK)
--   role_name       user_name
--   description     email
--   active          password_hash
--                   google_id
--                   auth_provider
--                   phone_number
--                   date_of_birth
--                   role_id (FK -> roles.role_id)
--                   is_active
--                   email_verified
--                   created_at
--                   updated_at
-- ---------------------------------------------------------------------------
