-- Verify tables, relationships and join table in MySQL
USE studentdb;

SHOW TABLES;
-- expected: address, courses, departments, student_course, students

SELECT * FROM students;
SELECT * FROM address;
SELECT * FROM departments;
SELECT * FROM courses;
SELECT * FROM student_course;

-- One-to-One: student with address
SELECT s.student_id, s.student_name, a.city
FROM students s JOIN address a ON s.address_id = a.address_id;

-- One-to-Many: students per department
SELECT d.name AS department, COUNT(s.student_id) AS total
FROM departments d LEFT JOIN students s ON s.department_id = d.department_id
GROUP BY d.name;

-- Many-to-Many: students and their courses
SELECT s.student_name, c.course_name
FROM students s
JOIN student_course sc ON s.student_id = sc.student_id
JOIN courses c ON c.course_id = sc.course_id
ORDER BY s.student_name;
