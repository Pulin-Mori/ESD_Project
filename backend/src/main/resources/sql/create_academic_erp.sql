-- ============================================================================
-- Academic-ERP: Course Creation Module (ESD Mini Project)
-- Script 1 of 3: create_academic_erp.sql
-- Purpose: Create database and tables WITHOUT foreign key or unique constraints
-- ============================================================================

CREATE DATABASE IF NOT EXISTS academic_erp;
USE academic_erp;

-- Drop tables in reverse dependency order if re-initializing cleanly
DROP TABLE IF EXISTS Course_Prerequisite;
DROP TABLE IF EXISTS Specialisation_Course;
DROP TABLE IF EXISTS Course_Schedule;
DROP TABLE IF EXISTS Specialisation;
DROP TABLE IF EXISTS Courses;
DROP TABLE IF EXISTS Employees;
DROP TABLE IF EXISTS Departments;

-- 1. Departments
CREATE TABLE Departments (
    department_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    capacity INT NOT NULL
);

-- 2. Employees
CREATE TABLE Employees (
    employee_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(150) NOT NULL,
    title VARCHAR(100),
    photograph_path VARCHAR(255),
    department BIGINT
);

-- 3. Courses
CREATE TABLE Courses (
    course_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    year INT NOT NULL,
    term VARCHAR(50) NOT NULL,
    faculty VARCHAR(150) NOT NULL,
    credits INT NOT NULL,
    capacity INT NOT NULL
);

-- 4. Course_Schedule
CREATE TABLE Course_Schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    time VARCHAR(50) NOT NULL,
    day VARCHAR(20) NOT NULL,
    room VARCHAR(50) NOT NULL,
    building VARCHAR(100) NOT NULL
);

-- 5. Specialisation
CREATE TABLE Specialisation (
    specialisation_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    year INT NOT NULL,
    credits_required INT NOT NULL
);

-- 6. Specialisation_Course
CREATE TABLE Specialisation_Course (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    specialisation_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL
);

-- 7. Course_Prerequisite
CREATE TABLE Course_Prerequisite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    prerequisite BIGINT NOT NULL,
    description VARCHAR(500)
);
