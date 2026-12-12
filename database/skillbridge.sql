-- SkillBridge database schema for MySQL 8.0+
-- Run this file in MySQL Workbench before starting the Java application.
CREATE DATABASE IF NOT EXISTS skillbridge
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE skillbridge;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(160) NOT NULL UNIQUE,
  password_hash VARCHAR(300) NOT NULL,
  salt VARCHAR(100) NOT NULL,
  department VARCHAR(100) DEFAULT 'CSE',
  bio VARCHAR(500) DEFAULT '',
  role VARCHAR(20) DEFAULT 'STUDENT',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS skills (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  title VARCHAR(120) NOT NULL,
  category VARCHAR(80) DEFAULT 'Other',
  level VARCHAR(30) DEFAULT 'Beginner',
  skill_type VARCHAR(20) DEFAULT 'TEACH',
  description VARCHAR(500) DEFAULT '',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_skills_user FOREIGN KEY (user_id)
    REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_skills_title (title),
  INDEX idx_skills_user (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS exchange_requests (
  id INT AUTO_INCREMENT PRIMARY KEY,
  skill_id INT NOT NULL,
  requester_id INT NOT NULL,
  owner_id INT NOT NULL,
  message VARCHAR(500) DEFAULT '',
  status VARCHAR(30) DEFAULT 'PENDING',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_exchange_skill FOREIGN KEY (skill_id)
    REFERENCES skills(id) ON DELETE CASCADE,
  CONSTRAINT fk_exchange_requester FOREIGN KEY (requester_id)
    REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_exchange_owner FOREIGN KEY (owner_id)
    REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_exchange_requester (requester_id),
  INDEX idx_exchange_owner (owner_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  body VARCHAR(500) NOT NULL,
  is_read BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notifications_user FOREIGN KEY (user_id)
    REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_notifications_user (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS messages (
  id INT AUTO_INCREMENT PRIMARY KEY,
  sender_id INT NOT NULL,
  receiver_id INT NOT NULL,
  body VARCHAR(1000) NOT NULL,
  is_read BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id)
    REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_messages_receiver FOREIGN KEY (receiver_id)
    REFERENCES users(id) ON DELETE CASCADE,
  INDEX idx_messages_pair (sender_id, receiver_id),
  INDEX idx_messages_receiver (receiver_id)
) ENGINE=InnoDB;

-- Register through the application's Create a student account screen.
-- To promote an account to admin after registration, run:
-- UPDATE users SET role='ADMIN' WHERE email='your-email@example.com';
