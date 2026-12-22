-- USERS TABLE
CREATE TABLE users
(
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    email          VARCHAR(255) NOT NULL UNIQUE,
    password       VARCHAR(255) NOT NULL,
    is_active      BIT          NOT NULL DEFAULT 1,
    first_name     VARCHAR(100) NOT NULL,
    last_name      VARCHAR(100) NULL,
    age            BIGINT NULL,
    gender         ENUM('MALE', 'FEMALE', 'OTHER') NULL,
    marital_status ENUM('SINGLE', 'MARRIED') NULL,
    created_at     DATETIMEOFFSET(7)    NOT NULL DEFAULT SYSUTCDATETIME(),
    updated_at     DATETIMEOFFSET(7)    NOT NULL DEFAULT SYSUTCDATETIME()
);

-- RESIDENTIAL DETAILS TABLE (One to One mapping with Users)
CREATE TABLE residential_details
(
    id               BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id          BIGINT       NOT NULL UNIQUE,
    address          VARCHAR(255) NOT NULL,
    city             VARCHAR(100) NOT NULL,
    state            VARCHAR(100) NOT NULL,
    country          VARCHAR(100) NOT NULL,
    contact_number1 VARCHAR(20)  NOT NULL,
    contact_number2 VARCHAR(20) NULL,
    updated_at       DATETIMEOFFSET(7)    NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_residential_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- OFFICIAL DETAILS TABLE (One to One mapping with Users)
CREATE TABLE official_details
(
    id                    BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id               BIGINT       NOT NULL UNIQUE,
    employee_code         VARCHAR(100) NOT NULL UNIQUE,
    address               VARCHAR(255) NOT NULL,
    city                  VARCHAR(100) NOT NULL,
    state                 VARCHAR(100) NOT NULL,
    country               VARCHAR(100) NOT NULL,
    contact_number    VARCHAR(20)  NOT NULL,
    company_email         VARCHAR(255) NOT NULL UNIQUE ,
    company_name          VARCHAR(255) NOT NULL,
    updated_at            DATETIMEOFFSET(7)    NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_official_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
