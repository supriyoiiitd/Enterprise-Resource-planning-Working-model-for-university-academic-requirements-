-- ==========================================
-- PART 1: AUTHENTICATION DATABASE
-- ==========================================
DROP DATABASE IF EXISTS univ_auth;
CREATE DATABASE univ_auth;
USE univ_auth;

CREATE TABLE users_auth (
    user_id INT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    role VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    last_login TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ==========================================
-- PART 2: ERP DATABASE
-- ==========================================
DROP DATABASE IF EXISTS univ_erp;
CREATE DATABASE univ_erp;
USE univ_erp;

CREATE TABLE students (
    user_id INT PRIMARY KEY,
    roll_no VARCHAR(20),
    program VARCHAR(50),
    year INT
);

CREATE TABLE instructors (
    user_id INT PRIMARY KEY,
    department VARCHAR(50)
);

CREATE TABLE courses (
    course_code VARCHAR(20) PRIMARY KEY,
    title VARCHAR(100),
    credits INT
);

CREATE TABLE sections (
    section_id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20),
    section_name VARCHAR(10) DEFAULT 'A',
    instructor_id INT NULL,
    day_of_week VARCHAR(15),
    start_time VARCHAR(10),
    room VARCHAR(20),
    capacity INT,
    enrolled_count INT DEFAULT 0,
    FOREIGN KEY (course_code) REFERENCES courses(course_code),
    FOREIGN KEY (instructor_id) REFERENCES instructors(user_id)
);

CREATE TABLE enrollments (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT,
    section_id INT,
    status VARCHAR(20) DEFAULT 'ENROLLED',
    FOREIGN KEY (student_id) REFERENCES students(user_id),
    FOREIGN KEY (section_id) REFERENCES sections(section_id)
);

CREATE TABLE grades (
    grade_id INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT,
    component_name VARCHAR(50),
    score DOUBLE,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id)
);

CREATE TABLE settings (
    setting_key VARCHAR(50) PRIMARY KEY,
    setting_value VARCHAR(50)
);

-- ==========================================
-- SEED DATA (TEST ACCOUNTS)
-- ==========================================

-- 1. Initialize Settings
INSERT INTO settings (setting_key, setting_value) VALUES ('maintenance_on', 'false');

-- 2. Create Users (Auth DB)
USE univ_auth;

-- Password Hashes (Ensure these match what your PasswordUtil generates)
-- Default passwords:
-- admin1 / admin123
-- stu1   / student123
-- inst1  / instructor123

INSERT INTO users_auth (user_id, username, role, password_hash) VALUES 
(1, 'admin1', 'ADMIN', 'JAvlGPq9JyTdtvBO6x2llnRI1+gxwIyPqCKAn3THIKk='),
(2, 'stu1', 'STUDENT', 'cDsKPWrXW2SaKK3efYPGJR2kV1SSY7x/9F7HCbCoRIs='),
(3, 'inst1', 'INSTRUCTOR', 'wUN6VfbpO3BJxAZK8bCSCXTjg6Q1KD9dCwSW7kqKR7U=');

-- 3. Create Profiles (ERP DB)
USE univ_erp;

INSERT INTO students (user_id, roll_no, program, year) VALUES (2, '2024001', 'CS', 2024);
INSERT INTO instructors (user_id, department) VALUES (3, 'Computer Science');

-- 4. Create Sample Course & Section
INSERT INTO courses (course_code, title, credits) VALUES ('CS101', 'Intro to Java', 4);

INSERT INTO sections (course_code, section_name, instructor_id, day_of_week, start_time, room, capacity) 
VALUES ('CS101', 'A', 3, 'MONDAY', '09:00', 'Room 101', 30);