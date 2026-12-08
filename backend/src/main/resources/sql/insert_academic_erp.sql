-- ============================================================================
-- Academic-ERP: Course Creation Module (ESD Mini Project)
-- Script 3 of 3: insert_academic_erp.sql
-- Purpose: Seed Departments, Employees (Admin & Normal User), Specialisations,
--          and existing Courses (with sample schedules, specialisations, and
--          prerequisites).
-- ============================================================================

USE academic_erp;

-- 1. Seed Departments (Must include 'Admin' for RBAC ROLE_ADMIN resolution)
INSERT INTO Departments (department_id, name, capacity) VALUES
    (1, 'Admin', 25),
    (2, 'CSE', 150),
    (3, 'ECE', 100),
    (4, 'Data Science and AI', 80);

-- 2. Seed Employees
-- IMPORTANT: Update the email values below if testing with different Google accounts:
--   - Employee 1 belongs to 'Admin' (department_id = 1) -> Granted ROLE_ADMIN
--   - Employee 2 belongs to 'CSE'   (department_id = 2) -> Granted ROLE_USER
INSERT INTO Employees (employee_id, first_name, last_name, email, title, photograph_path, department) VALUES
    (1, 'Pulin', 'Mori (Admin)', 'pulin.mori1@gmail.com', 'Academic Registrar', '/images/employees/admin1.jpg', 1),
    (2, 'Pulin', 'Mori (Faculty)', 'pulin.mori2@gmail.com', 'Assistant Professor', '/images/employees/cse1.jpg', 2),
    (3, 'Ananya', 'Sharma', 'ananya.sharma@iiitb.ac.in', 'Senior Administrative Officer', '/images/employees/admin2.jpg', 1),
    (4, 'Rohan', 'Deshmukh', 'rohan.deshmukh@iiitb.ac.in', 'Associate Professor', '/images/employees/ece1.jpg', 3);

-- 3. Seed Specialisations (4 sample specialisations)
INSERT INTO Specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
    (1, 'SPEC-AIML', 'Artificial Intelligence & Machine Learning', 'Focuses on deep learning, statistical machine learning, computer vision, and natural language processing.', 2026, 20),
    (2, 'SPEC-SYS', 'Computer Systems & Software Engineering', 'Covers distributed systems, cloud infrastructure, operating systems, and enterprise software architecture.', 2026, 20),
    (3, 'SPEC-DS', 'Data Science & Big Data Analytics', 'Focuses on scalable data engineering, data mining, statistical modeling, and visual analytics.', 2026, 16),
    (4, 'SPEC-SEC', 'Cybersecurity & Network Systems', 'Covers cryptography, network security, secure systems engineering, and vulnerability analysis.', 2026, 16);

-- 4. Seed Existing Courses (4 foundational courses available as Pre-requisites)
INSERT INTO Courses (course_id, course_code, name, description, year, term, faculty, credits, capacity) VALUES
    (1, 'CS-501', 'Algorithms and Data Structures', 'Design and analysis of fundamental data structures, graph algorithms, dynamic programming, and NP-completeness.', 2026, 'Term 1', 'Prof. Meenakshi D''Souza', 4, 180),
    (2, 'CS-511', 'Software Systems', 'Operating systems internals, concurrency, memory management, file systems, and Linux system programming.', 2026, 'Term 1', 'Prof. Thangaraju B.', 4, 180),
    (3, 'AI-501', 'Mathematics for Machine Learning', 'Linear algebra, multivariate calculus, probability theory, and convex optimization foundations for ML.', 2026, 'Term 1', 'Prof. Sushree Behera', 4, 150),
    (4, 'CS-513', 'Enterprise Software Development', 'Full-stack enterprise architecture using Spring Boot, ORM/JPA, REST APIs, OAuth 2.0 RBAC, and React.', 2026, 'Term 1', 'Prof. Thangaraju B.', 4, 160);

-- 5. Seed Sample Course Schedules
INSERT INTO Course_Schedule (course_id, day, time, room, building) VALUES
    (1, 'Monday', '09:30 - 11:00', 'R-101', 'Ramanujan Block'),
    (1, 'Wednesday', '09:30 - 11:00', 'R-101', 'Ramanujan Block'),
    (2, 'Tuesday', '09:30 - 11:00', 'R-102', 'Ramanujan Block'),
    (2, 'Thursday', '09:30 - 11:00', 'R-102', 'Ramanujan Block'),
    (3, 'Monday', '11:15 - 12:45', 'A-201', 'Aryabhatta Block'),
    (3, 'Wednesday', '11:15 - 12:45', 'A-201', 'Aryabhatta Block'),
    (4, 'Tuesday', '14:00 - 15:30', 'R-103', 'Ramanujan Block'),
    (4, 'Friday', '14:00 - 15:30', 'R-103', 'Ramanujan Block');

-- 6. Seed Sample Specialisation-Course Mappings
INSERT INTO Specialisation_Course (specialisation_id, course_id) VALUES
    (2, 1),
    (2, 2),
    (1, 3),
    (2, 4);

-- 7. Seed Sample Course Prerequisites
INSERT INTO Course_Prerequisite (course_id, prerequisite, description) VALUES
    (4, 1, 'Strong programming fundamentals and algorithmic problem-solving skills'),
    (4, 2, 'Understanding of processes, networking basics, and client-server architecture');
