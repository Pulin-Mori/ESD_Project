-- ============================================================================
-- Academic-ERP: Course Creation Module (ESD Mini Project)
-- Script 2 of 3: alter_academic_erp.sql
-- Purpose: Add all UNIQUE constraints and FOREIGN KEY constraints via ALTER TABLE
-- ============================================================================

USE academic_erp;

-- ============================================================================
-- 1. UNIQUE Constraints
-- ============================================================================

ALTER TABLE Departments
    ADD CONSTRAINT uk_departments_name UNIQUE (name);

ALTER TABLE Employees
    ADD CONSTRAINT uk_employees_email UNIQUE (email);

ALTER TABLE Courses
    ADD CONSTRAINT uk_courses_course_code UNIQUE (course_code);

ALTER TABLE Specialisation
    ADD CONSTRAINT uk_specialisation_code UNIQUE (code);

ALTER TABLE Course_Schedule
    ADD CONSTRAINT uk_course_schedule_slot UNIQUE (course_id, day, time);

ALTER TABLE Specialisation_Course
    ADD CONSTRAINT uk_specialisation_course UNIQUE (specialisation_id, course_id);

ALTER TABLE Course_Prerequisite
    ADD CONSTRAINT uk_course_prerequisite UNIQUE (course_id, prerequisite);

-- ============================================================================
-- 2. FOREIGN KEY Constraints
-- ============================================================================

-- Employees.department -> Departments.department_id
ALTER TABLE Employees
    ADD CONSTRAINT fk_employees_department
    FOREIGN KEY (department) REFERENCES Departments (department_id)
    ON UPDATE CASCADE
    ON DELETE SET NULL;

-- Course_Schedule.course_id -> Courses.course_id
ALTER TABLE Course_Schedule
    ADD CONSTRAINT fk_course_schedule_course
    FOREIGN KEY (course_id) REFERENCES Courses (course_id)
    ON UPDATE CASCADE
    ON DELETE CASCADE;

-- Specialisation_Course.specialisation_id -> Specialisation.specialisation_id
ALTER TABLE Specialisation_Course
    ADD CONSTRAINT fk_spec_course_specialisation
    FOREIGN KEY (specialisation_id) REFERENCES Specialisation (specialisation_id)
    ON UPDATE CASCADE
    ON DELETE CASCADE;

-- Specialisation_Course.course_id -> Courses.course_id
ALTER TABLE Specialisation_Course
    ADD CONSTRAINT fk_spec_course_course
    FOREIGN KEY (course_id) REFERENCES Courses (course_id)
    ON UPDATE CASCADE
    ON DELETE CASCADE;

-- Course_Prerequisite.course_id -> Courses.course_id
ALTER TABLE Course_Prerequisite
    ADD CONSTRAINT fk_course_prereq_course
    FOREIGN KEY (course_id) REFERENCES Courses (course_id)
    ON UPDATE CASCADE
    ON DELETE CASCADE;

-- Course_Prerequisite.prerequisite -> Courses.course_id
ALTER TABLE Course_Prerequisite
    ADD CONSTRAINT fk_course_prereq_prerequisite
    FOREIGN KEY (prerequisite) REFERENCES Courses (course_id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT;
