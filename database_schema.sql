-- Enhanced Student Management System Database Schema
-- Run this script to create the complete database

USE studata;

-- Drop existing tables if needed
DROP TABLE IF EXISTS grades;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS users;

-- Users table for login authentication
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    role ENUM('admin', 'teacher', 'student') DEFAULT 'student',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Enhanced Students table
CREATE TABLE students (
    student_id VARCHAR(20) PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15),
    major VARCHAR(50) NOT NULL,
    gpa DECIMAL(3,2),
    date_of_birth DATE,
    enrollment_date DATE,
    status ENUM('active', 'inactive', 'graduated') DEFAULT 'active',
    address TEXT,
    guardian_name VARCHAR(100),
    guardian_phone VARCHAR(15),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Courses table
CREATE TABLE courses (
    course_id VARCHAR(20) PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    course_code VARCHAR(20) UNIQUE NOT NULL,
    instructor VARCHAR(100),
    credits INT DEFAULT 3,
    semester VARCHAR(20),
    max_capacity INT DEFAULT 30,
    enrolled_count INT DEFAULT 0,
    status ENUM('active', 'inactive') DEFAULT 'active'
);

-- Enrollments table
CREATE TABLE enrollments (
    enrollment_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(20) NOT NULL,
    course_id VARCHAR(20) NOT NULL,
    enrollment_date DATE,
    status ENUM('registered', 'completed', 'dropped') DEFAULT 'registered',
    UNIQUE KEY unique_enrollment (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
);

-- Grades table
CREATE TABLE grades (
    grade_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(20) NOT NULL,
    course_id VARCHAR(20) NOT NULL,
    assignment_type VARCHAR(50),
    grade_value DECIMAL(5,2),
    max_points DECIMAL(5,2),
    grade_percentage DECIMAL(5,2),
    remarks TEXT,
    graded_date DATE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
);

-- Insert default admin user (username: admin, password: admin123)
INSERT INTO users (username, password, email, role) VALUES
('admin', 'admin123', 'admin@sms.com', 'admin'),
('teacher1', 'teacher123', 'teacher1@sms.com', 'teacher'),
('student1', 'student123', 'student1@sms.com', 'student');

-- Insert existing student data
INSERT INTO students (student_id, first_name, last_name, email, phone, major, gpa, date_of_birth, status) VALUES
('001', 'Sankar', 'Nagarapu', 'sankar@example.com', '9398068299', 'EEE', 7.0, '2002-06-24', 'active'),
('002', 'Dharani', 'Nagarapu', 'dharani@example.com', '9133501412', 'CSE', 8.0, '2004-06-05', 'active'),
('003', 'Sindhu', 'Makarapu', 'sindhu@example.com', '9133505025', 'CSE', 10.0, '2004-06-25', 'active'),
('004', 'Sneha', 'Kurma', 'sneha@example.com', '9548625756', 'CSE', 10.0, '2004-06-27', 'active'),
('005', 'Meghana', 'Null', 'meghana@example.com', '9548651652', 'CSE', 10.0, '2004-05-22', 'active');

-- Insert sample courses
INSERT INTO courses (course_id, course_name, course_code, instructor, credits, semester, max_capacity, enrolled_count) VALUES
('CS101', 'Introduction to Computer Science', 'CS101', 'Dr. Smith', 3, 'Fall 2024', 30, 0),
('CS201', 'Data Structures and Algorithms', 'CS201', 'Dr. Johnson', 4, 'Fall 2024', 25, 0),
('MATH301', 'Calculus III', 'MATH301', 'Prof. Brown', 3, 'Fall 2024', 40, 0),
('ENG101', 'English Composition', 'ENG101', 'Prof. Davis', 3, 'Fall 2024', 35, 0),
('PHYS201', 'Physics for Engineers', 'PHYS201', 'Dr. Wilson', 4, 'Fall 2024', 30, 0);


