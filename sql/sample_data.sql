USE university_registration_db;

INSERT IGNORE INTO departments (department_id, department_name) VALUES
(1, 'Computer Science'),
(2, 'Electronics'),
(3, 'Mechanical Engineering'),
(4, 'Business Administration'),
(5, 'Civil Engineering');

INSERT IGNORE INTO students (student_id, full_name, email, department_id) VALUES
(1, 'Aarav Sharma', 'aarav.sharma@university.edu', 1),
(2, 'Diya Patel', 'diya.patel@university.edu', 2),
(3, 'Rohan Mehta', 'rohan.mehta@university.edu', 1),
(4, 'Sneha Iyer', 'sneha.iyer@university.edu', 4);

INSERT IGNORE INTO users (user_id, username, password, student_id) VALUES
(1, 'aarav', 'pass123', 1),
(2, 'diya', 'pass123', 2),
(3, 'rohan', 'pass123', 3),
(4, 'sneha', 'pass123', 4);

INSERT IGNORE INTO courses (course_id, course_code, course_name, department_id) VALUES
(1, 'CS101', 'Introduction to Programming', 1),
(2, 'CS201', 'Data Structures', 1),
(3, 'EC101', 'Basic Electronics', 2),
(4, 'ME101', 'Engineering Mechanics', 3),
(5, 'BA101', 'Principles of Management', 4);

INSERT IGNORE INTO enrollments (enrollment_id, student_id, course_id) VALUES
(1, 1, 1),
(2, 1, 2),
(3, 2, 3),
(4, 3, 1),
(5, 4, 5);
