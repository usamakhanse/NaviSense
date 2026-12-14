-- NaviSense database for MySQL 8.0+ / MySQL Workbench
CREATE DATABASE IF NOT EXISTS navisense_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE navisense_db;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(190) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS floors (
  id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80) NOT NULL UNIQUE,
  sort_order INT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS destinations (
  id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  floor_id INT UNSIGNED NOT NULL,
  name VARCHAR(120) NOT NULL,
  description VARCHAR(500) NOT NULL DEFAULT '',
  map_x DECIMAL(7,4) NULL,
  map_y DECIMAL(7,4) NULL,
  CONSTRAINT fk_destinations_floor FOREIGN KEY (floor_id) REFERENCES floors(id) ON DELETE CASCADE,
  UNIQUE KEY uq_destination_floor_name (floor_id, name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS recent_routes (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  floor_id INT UNSIGNED NOT NULL,
  destination_id INT UNSIGNED NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_routes_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_routes_floor FOREIGN KEY (floor_id) REFERENCES floors(id),
  CONSTRAINT fk_routes_destination FOREIGN KEY (destination_id) REFERENCES destinations(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS search_history (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  destination_id INT UNSIGNED NOT NULL,
  searched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_history_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_history_destination FOREIGN KEY (destination_id) REFERENCES destinations(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS help_contacts (
  id INT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(100) NOT NULL,
  details VARCHAR(500) NOT NULL,
  phone VARCHAR(40) NULL
) ENGINE=InnoDB;

INSERT IGNORE INTO floors (id, name, sort_order) VALUES
(1, 'Ground Floor', 1), (2, 'First Floor', 2), (3, 'Second Floor', 3);
INSERT IGNORE INTO destinations (floor_id, name, description, map_x, map_y) VALUES
(1, 'Library', 'Library on Ground Floor', 0.8400, 0.1500),
(1, 'Computer Lab', 'Computer Lab on Ground Floor', 0.6200, 0.5500),
(1, 'Office', 'Office on Ground Floor', 0.5000, 0.5000),
(1, 'Cafeteria', 'Cafeteria on Ground Floor', 0.2500, 0.7200),
(2, 'Library', 'Library on First Floor', 0.8400, 0.1500),
(2, 'Computer Lab', 'Computer Lab on First Floor', 0.6200, 0.5500),
(2, 'Office', 'Office on First Floor', 0.5000, 0.5000),
(2, 'Cafeteria', 'Cafeteria on First Floor', 0.2500, 0.7200),
(3, 'Library', 'Library on Second Floor', 0.8400, 0.1500),
(3, 'Computer Lab', 'Computer Lab on Second Floor', 0.6200, 0.5500),
(3, 'Office', 'Office on Second Floor', 0.5000, 0.5000),
(3, 'Cafeteria', 'Cafeteria on Second Floor', 0.2500, 0.7200);
INSERT IGNORE INTO help_contacts (id, title, details, phone) VALUES
(1, 'Reception', 'Please visit the reception desk.', NULL),
(2, 'Emergency Exit', 'Follow the emergency exit signs.', NULL),
(3, 'Security Desk', 'Please contact the security desk.', NULL),
(4, 'Contact Help', 'Please contact mall staff for assistance.', NULL);
