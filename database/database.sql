-- UniAccounts database schema for XAMPP / phpMyAdmin / MySQL
CREATE DATABASE IF NOT EXISTS uniaccounts
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE uniaccounts;

CREATE TABLE IF NOT EXISTS students (
    id           VARCHAR(50)  NOT NULL,
    full_name    VARCHAR(200) NOT NULL,
    email        VARCHAR(200) NOT NULL,
    phone        VARCHAR(50)  NULL,
    level        VARCHAR(2)   NOT NULL DEFAULT 'L1',
    major        VARCHAR(150) NULL,
    scholarship  BOOLEAN      NOT NULL DEFAULT FALSE,
    status       VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    PRIMARY KEY (id),
    CONSTRAINT chk_student_level CHECK (level IN ('L1','L2','L3','M1','M2')),
    CONSTRAINT chk_student_status CHECK (status IN ('PENDING','ACTIVE','SUSPENDED','CLOSED'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS student_courses (
    student_id VARCHAR(50)  NOT NULL,
    course     VARCHAR(150) NOT NULL,
    PRIMARY KEY (student_id, course),
    CONSTRAINT fk_courses_student
      FOREIGN KEY (student_id) REFERENCES students(id)
      ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS audit_log (
    id         BIGINT NOT NULL AUTO_INCREMENT,
    message    TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB;
