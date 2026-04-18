-- Hostel_Management System Database Schema
-- Run this script in MySQL to create the database and tables

CREATE DATABASE IF NOT EXISTS hostel_management;
USE hostel_management;

-- Students table
CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(100) NOT NULL,
    course VARCHAR(50) NOT NULL
);

-- Rooms table
CREATE TABLE IF NOT EXISTS rooms (
    room_id INT PRIMARY KEY,
    room_type VARCHAR(10) NOT NULL CHECK (room_type IN ('Single', 'Double')),
    capacity INT NOT NULL,
    occupied INT NOT NULL DEFAULT 0
);

-- Allocations table
CREATE TABLE IF NOT EXISTS allocations (
    allocation_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    room_id INT NOT NULL,
    date_of_joining DATE NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE
);

-- Fees table
CREATE TABLE IF NOT EXISTS fees (
    fee_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    amount DOUBLE NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'Unpaid' CHECK (status IN ('Paid', 'Unpaid')),
    payment_date DATE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- ============================================
-- Sample Data (optional - for testing)
-- ============================================

INSERT INTO rooms (room_id, room_type, capacity, occupied) VALUES
(101, 'Single', 1, 0),
(102, 'Single', 1, 0),
(201, 'Double', 2, 0),
(202, 'Double', 2, 0),
(301, 'Single', 1, 0);

INSERT INTO students (name, phone, email, course) VALUES
('Rahul Sharma', '9876543210', 'rahul@email.com', 'BCA'),
('Priya Patel', '9876543211', 'priya@email.com', 'BBA'),
('Amit Kumar', '9876543212', 'amit@email.com', 'B.Tech');
