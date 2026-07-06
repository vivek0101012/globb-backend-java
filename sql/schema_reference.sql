-- Globb Java backend — reference schema.
--
-- You do NOT need to run this by hand: with `spring.jpa.hibernate.ddl-auto=update`
-- (the default in application.yml), Hibernate creates/updates these exact tables
-- from the entities in com.globb.backend.entity on startup, the same way the
-- original Node backend's `npm run db:init` did from sql/schema.sql.
--
-- This file is kept purely as a human-readable reference of the resulting
-- shape, and as a starting point if you later switch to Flyway/Liquibase for
-- production migrations (recommended once you stop using ddl-auto=update).

CREATE DATABASE IF NOT EXISTS globb
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE globb;

CREATE TABLE IF NOT EXISTS users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL,
  email         VARCHAR(120) NOT NULL,
  phone         VARCHAR(20)  NULL,
  password_hash VARCHAR(255) NULL,
  auth_provider VARCHAR(20)  NOT NULL DEFAULT 'local',
  auth0_sub     VARCHAR(255) NULL,
  balance       DECIMAL(15,2) NOT NULL DEFAULT 100000.00,
  created_at    TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_users_email UNIQUE (email),
  CONSTRAINT uk_users_auth0_sub UNIQUE (auth0_sub)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS portfolios (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id          BIGINT NOT NULL,
  product_name     VARCHAR(20) NOT NULL,
  current_quantity INT NOT NULL DEFAULT 0,
  average_price    DECIMAL(15,4) NOT NULL DEFAULT 0,
  created_at       TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_portfolios_user_product UNIQUE (user_id, product_name),
  CONSTRAINT fk_portfolios_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transactions (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id      BIGINT NOT NULL,
  product_name VARCHAR(20) NOT NULL,
  type         VARCHAR(4) NOT NULL, -- 'BUY' | 'SELL' (Hibernate EnumType.STRING)
  quantity     INT NOT NULL,
  price        DECIMAL(15,4) NOT NULL,
  timestamp    TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_transactions_user_product ON transactions(user_id, product_name);
