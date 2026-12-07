CREATE DATABASE IF NOT EXISTS docchase
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE docchase;

CREATE TABLE clients (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(150) NOT NULL,
  email       VARCHAR(190) NOT NULL UNIQUE,
  phone       VARCHAR(30),
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE requests (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  client_id         BIGINT NOT NULL,
  title             VARCHAR(200) NOT NULL,
  due_date          DATE NOT NULL,
  status            ENUM('PENDING','PARTIAL','COMPLETE') NOT NULL DEFAULT 'PENDING',
  magic_token_hash  CHAR(64) UNIQUE,
  token_expires_at  DATETIME,
  last_reminder_at  DATETIME,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_requests_client
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE,
  INDEX idx_requests_client (client_id),
  INDEX idx_requests_due (due_date)
) ENGINE=InnoDB;

CREATE TABLE files (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  request_id     BIGINT NOT NULL,
  client_id      BIGINT NOT NULL,
  original_name  VARCHAR(255) NOT NULL,
  stored_name    VARCHAR(255) NOT NULL UNIQUE,
  content_type   ENUM('application/pdf','image/jpeg') NOT NULL,
  size_bytes     INT UNSIGNED NOT NULL,
  status         ENUM('PENDING','ACCEPTED','REJECTED','RESUBMIT_REQUESTED') NOT NULL DEFAULT 'PENDING',
  review_note    VARCHAR(500),
  uploaded_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_files_request
    FOREIGN KEY (request_id) REFERENCES requests(id) ON DELETE CASCADE,
  CONSTRAINT fk_files_client
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE,
  CONSTRAINT chk_files_size CHECK (size_bytes <= 10485760)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS accountants (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100)  NOT NULL,
    email         VARCHAR(255)  NOT NULL UNIQUE,
    password_hash VARCHAR(255)  NOT NULL,
    created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;