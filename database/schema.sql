CREATE DATABASE IF NOT EXISTS kitab_saathi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE kitab_saathi;

CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(190) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('USER','ORGANIZATION','ADMIN') NOT NULL DEFAULT 'USER',
  account_status ENUM('ACTIVE','SUSPENDED','PENDING') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE sessions (
  token CHAR(36) PRIMARY KEY,
  user_id BIGINT NOT NULL,
  expires_at TIMESTAMP NOT NULL,
  CONSTRAINT fk_session_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_sessions_expiry (expires_at)
);

CREATE TABLE organizations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  owner_user_id BIGINT NOT NULL UNIQUE,
  organization_name VARCHAR(160) NOT NULL,
  organization_type VARCHAR(80) NOT NULL,
  description TEXT,
  location VARCHAR(160),
  contact_email VARCHAR(190),
  verification_status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_org_owner FOREIGN KEY (owner_user_id) REFERENCES users(id)
);

CREATE TABLE resources (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  donor_user_id BIGINT NOT NULL,
  organization_id BIGINT NULL,
  title VARCHAR(180) NOT NULL,
  category VARCHAR(80) NOT NULL,
  subject VARCHAR(120),
  course VARCHAR(120),
  language VARCHAR(80),
  item_condition VARCHAR(40) NOT NULL,
  quantity INT NOT NULL,
  available_quantity INT NOT NULL,
  description TEXT NOT NULL,
  image_url VARCHAR(500),
  location VARCHAR(160),
  status ENUM('AVAILABLE','RESERVED','COMPLETED','ARCHIVED') NOT NULL DEFAULT 'AVAILABLE',
  donor_note TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_resource_donor FOREIGN KEY (donor_user_id) REFERENCES users(id),
  CONSTRAINT fk_resource_org FOREIGN KEY (organization_id) REFERENCES organizations(id),
  CONSTRAINT chk_resource_quantity CHECK (quantity > 0 AND available_quantity >= 0 AND available_quantity <= quantity),
  INDEX idx_resources_search (category, subject, course, language, status),
  INDEX idx_resources_location (location)
);

CREATE TABLE wanted_lists (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  seeker_user_id BIGINT NOT NULL,
  title VARCHAR(180) NOT NULL,
  category VARCHAR(80), subject VARCHAR(120), course VARCHAR(120), language VARCHAR(80),
  quantity_required INT NOT NULL,
  description TEXT,
  preferred_location VARCHAR(160),
  status ENUM('OPEN','FULFILLED','CLOSED') NOT NULL DEFAULT 'OPEN',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_wanted_seeker FOREIGN KEY (seeker_user_id) REFERENCES users(id),
  CONSTRAINT chk_wanted_quantity CHECK (quantity_required > 0)
);

CREATE TABLE resource_requests (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  resource_id BIGINT NOT NULL,
  requester_user_id BIGINT NOT NULL,
  quantity_requested INT NOT NULL,
  message VARCHAR(500),
  status ENUM('REQUESTED','ACCEPTED','REJECTED','CANCELLED','COMPLETED') NOT NULL DEFAULT 'REQUESTED',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_request_resource FOREIGN KEY (resource_id) REFERENCES resources(id),
  CONSTRAINT fk_requester FOREIGN KEY (requester_user_id) REFERENCES users(id),
  CONSTRAINT uq_open_request UNIQUE (resource_id, requester_user_id, status),
  CONSTRAINT chk_request_quantity CHECK (quantity_requested > 0),
  INDEX idx_requests_donor_flow (resource_id, status)
);

CREATE TABLE handovers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  resource_request_id BIGINT NOT NULL UNIQUE,
  donor_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
  recipient_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
  handover_date DATE,
  status ENUM('PENDING_CONFIRMATION','COMPLETED') NOT NULL DEFAULT 'PENDING_CONFIRMATION',
  CONSTRAINT fk_handover_request FOREIGN KEY (resource_request_id) REFERENCES resource_requests(id)
);

CREATE TABLE campaigns (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  organization_id BIGINT NOT NULL,
  title VARCHAR(180) NOT NULL,
  description TEXT NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  target_quantity INT NOT NULL,
  status ENUM('DRAFT','ACTIVE','COMPLETED','CLOSED') NOT NULL DEFAULT 'DRAFT',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_campaign_org FOREIGN KEY (organization_id) REFERENCES organizations(id),
  CONSTRAINT chk_campaign_dates CHECK (end_date >= start_date),
  CONSTRAINT chk_campaign_target CHECK (target_quantity > 0)
);

CREATE TABLE stories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  handover_id BIGINT NOT NULL,
  author_user_id BIGINT NOT NULL,
  message TEXT NOT NULL,
  consent_to_publish BOOLEAN NOT NULL DEFAULT FALSE,
  status ENUM('PENDING','PUBLISHED','HIDDEN') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_story_handover FOREIGN KEY (handover_id) REFERENCES handovers(id),
  CONSTRAINT fk_story_author FOREIGN KEY (author_user_id) REFERENCES users(id)
);

CREATE TABLE reports (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  reporter_user_id BIGINT NOT NULL,
  target_type VARCHAR(40) NOT NULL,
  target_id BIGINT NOT NULL,
  reason VARCHAR(500) NOT NULL,
  status ENUM('OPEN','REVIEWED','DISMISSED') NOT NULL DEFAULT 'OPEN',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_reporter FOREIGN KEY (reporter_user_id) REFERENCES users(id),
  INDEX idx_reports_status (status, created_at)
);
