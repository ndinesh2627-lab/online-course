CREATE DATABASE IF NOT EXISTS termly;
USE termly;

CREATE TABLE users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(100) NOT NULL,
  email         VARCHAR(120) NOT NULL UNIQUE,
  phone         VARCHAR(20),
  password_hash VARCHAR(100) NOT NULL,          -- BCrypt hash, never the password
  role          ENUM('STUDENT','ADMIN') NOT NULL DEFAULT 'STUDENT',
  created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE courses (
  id          VARCHAR(10) PRIMARY KEY,
  name        VARCHAR(120) NOT NULL,
  dept        VARCHAR(60)  NOT NULL,
  credits     TINYINT NOT NULL,
  seats       INT NOT NULL,
  day_of_week TINYINT NOT NULL,                 -- 0 = Mon
  slot        TINYINT NOT NULL,                 -- 0 = 9:00
  description VARCHAR(300),
  lessons     TINYINT NOT NULL DEFAULT 8     -- lessons needed to finish the course
);

CREATE TABLE registrations (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  user_id        INT NOT NULL,
  course_id      VARCHAR(10) NOT NULL,
  status         ENUM('PENDING_PAYMENT','REGISTERED','COMPLETED') NOT NULL DEFAULT 'PENDING_PAYMENT',
  lessons_done   TINYINT NOT NULL DEFAULT 0,    -- learning progress
  payment_ref    VARCHAR(40),                   -- gateway reference only
  card_last4     CHAR(4),                       -- never store full card numbers or CVV
  amount         DECIMAL(10,2),
  paid_at        DATETIME,
  completed_at   DATETIME,
  certificate_id VARCHAR(30) UNIQUE,
  downloads      INT NOT NULL DEFAULT 0,        -- times the certificate was downloaded
  last_download  DATETIME,
  UNIQUE (user_id, course_id),
  FOREIGN KEY (user_id)   REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

CREATE TABLE complaints (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  user_id    INT NOT NULL,
  topic      VARCHAR(40) NOT NULL,
  course_id  VARCHAR(10),
  message    VARCHAR(600) NOT NULL,
  status     ENUM('OPEN','RESOLVED') NOT NULL DEFAULT 'OPEN',
  reply      VARCHAR(600),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Upgrading an existing database instead of recreating it:
-- ALTER TABLE courses ADD COLUMN lessons TINYINT NOT NULL DEFAULT 8;
-- ALTER TABLE registrations ADD COLUMN lessons_done TINYINT NOT NULL DEFAULT 0;
-- ALTER TABLE registrations ADD COLUMN downloads INT NOT NULL DEFAULT 0, ADD COLUMN last_download DATETIME;
