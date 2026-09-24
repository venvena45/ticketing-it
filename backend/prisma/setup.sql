-- Database: ticketing
-- Setup script for MySQL 8.x
-- Execute this in MySQL Workbench or CLI

CREATE DATABASE IF NOT EXISTS ticketing;
USE ticketing;

-- Users table
CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role ENUM('USER', 'TECHNICIAN', 'ADMIN') DEFAULT 'USER',
  division VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tickets table
CREATE TABLE IF NOT EXISTS tickets (
  id INT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(50) NOT NULL UNIQUE,
  title VARCHAR(255) NOT NULL,
  description TEXT,
  department VARCHAR(255) NOT NULL,
  priority ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
  status ENUM('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'WAITING_USER', 'RESOLVED', 'CLOSED') DEFAULT 'OPEN',
  reporter_id INT NOT NULL,
  assignee_id INT,
  sla_due DATETIME,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (reporter_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (assignee_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Comments table
CREATE TABLE IF NOT EXISTS comments (
  id INT AUTO_INCREMENT PRIMARY KEY,
  body TEXT NOT NULL,
  ticket_id INT NOT NULL,
  author_id INT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE,
  FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Attachments table
CREATE TABLE IF NOT EXISTS attachments (
  id INT AUTO_INCREMENT PRIMARY KEY,
  filename VARCHAR(255) NOT NULL,
  path VARCHAR(500) NOT NULL,
  mime_type VARCHAR(255),
  ticket_id INT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ticket_id) REFERENCES tickets(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert sample users (password: 'password123')
INSERT INTO users (name, email, password, role, division) VALUES
('Admin IT RSUD Soetomo', 'admin.it@rs-soetomo.id', '$2b$10$abcdefghijklmnopqrstuvwx', 'ADMIN', 'IT Department'),
('Budi Santoso', 'budi.santoso@rs-soetomo.id', '$2b$10$abcdefghijklmnopqrstuvwx', 'USER', 'ICU'),
('Ani Wijaya', 'ani.wijaya@rs-soetomo.id', '$2b$10$abcdefghijklmnopqrstuvwx', 'TECHNICIAN', 'IT Department');

-- Insert sample tickets
INSERT INTO tickets (code, title, description, department, priority, status, reporter_id, assignee_id, sla_due) VALUES
('TK-0001', '[ICU Bed 04] Patient Monitor Offline', 'Monitor tidak terhubung jaringan, pasien dalam kondisi kritis', 'ICU', 'CRITICAL', 'ASSIGNED', 2, 3, DATE_ADD(NOW(), INTERVAL 4 HOUR)),
('TK-0002', 'Printer UGD Tidak Mencetak', 'Toner habis dan kertas macet', 'UGD', 'HIGH', 'IN_PROGRESS', 2, 3, DATE_ADD(NOW(), INTERVAL 24 HOUR)),
('TK-0003', 'SIMRS Lambat Saat Input Pasien', 'Lambat saat input data pasien baru di frontdesk', 'Frontdesk', 'MEDIUM', 'WAITING_USER', 2, 3, DATE_ADD(NOW(), INTERVAL 48 HOUR)),
('TK-0004', 'WiFi Farmasi Lemah Di Gudang', 'Sinyal WiFi hilang di area gudang obat', 'Farmasi', 'LOW', 'RESOLVED', 2, NULL, DATE_ADD(NOW(), INTERVAL 72 HOUR));

-- Insert sample comments
INSERT INTO comments (body, ticket_id, author_id) VALUES
('Sudah diperiksa, akan segera ditangani', 1, 3),
('Toner baru sudah dipasang', 2, 3),
('Pasien sudah diinput, response time normal', 3, 3);
