-- Reporting queries (exercise 3 of Day 13). Run them in MySQL Workbench after the services have loaded their data.
--
-- They JOIN tables of different microservice databases. That is possible because all three databases are on
-- the SAME MySQL server, so they can be used for reports and for checking the data.
-- Application code must NEVER do this: each service may only read its own database
-- (other services' data is requested through their REST APIs or received as Kafka events).

-- Q1: All students with their department name
SELECT s.student_id, s.student_name, d.name AS department
FROM studentdb_ms2.students s
JOIN studentdb_ms2.departments d ON s.department_id = d.department_id
ORDER BY s.student_id;

-- Q2: Average marks and number of students per course
SELECT c.course_name, ROUND(AVG(m.marks), 2) AS avg_marks, COUNT(*) AS students
FROM marksdb_ms2.marks m
JOIN coursedb_ms2.courses c ON m.course_id = c.course_id
GROUP BY c.course_id, c.course_name
ORDER BY avg_marks DESC, c.course_name;

-- Q3: Top scorer in each course
SELECT course_name, student_name, marks
FROM (
    SELECT c.course_name, s.student_name, m.marks,
           ROW_NUMBER() OVER (PARTITION BY c.course_id ORDER BY m.marks DESC) AS rn
    FROM marksdb_ms2.marks m
    JOIN studentdb_ms2.students s ON s.student_id = m.student_id
    JOIN coursedb_ms2.courses c ON c.course_id = m.course_id
) ranked
WHERE rn = 1
ORDER BY course_name;

-- Q4: Students whose average is above the overall average
SELECT s.student_name, ROUND(AVG(m.marks), 2) AS avg_marks
FROM marksdb_ms2.marks m
JOIN studentdb_ms2.students s ON s.student_id = m.student_id
GROUP BY s.student_id, s.student_name
HAVING AVG(m.marks) > (SELECT AVG(marks) FROM marksdb_ms2.marks)
ORDER BY avg_marks DESC;

-- Q5: Students who have no marks yet
SELECT s.student_id, s.student_name
FROM studentdb_ms2.students s
WHERE NOT EXISTS (SELECT 1 FROM marksdb_ms2.marks m WHERE m.student_id = s.student_id)
ORDER BY s.student_id;

-- Q6: Student count and average marks per department
SELECT d.name AS department,
       COUNT(DISTINCT s.student_id) AS students,
       ROUND(AVG(m.marks), 2) AS avg_marks
FROM studentdb_ms2.departments d
JOIN studentdb_ms2.students s ON s.department_id = d.department_id
LEFT JOIN marksdb_ms2.marks m ON m.student_id = s.student_id
GROUP BY d.department_id, d.name
ORDER BY avg_marks DESC;

-- Q7: Grade distribution (same rules as the Marks Service)
SELECT CASE WHEN marks >= 90 THEN 'A+' WHEN marks >= 80 THEN 'A' WHEN marks >= 70 THEN 'B'
            WHEN marks >= 60 THEN 'C' WHEN marks >= 50 THEN 'D' ELSE 'F' END AS grade,
       COUNT(*) AS total
FROM marksdb_ms2.marks
GROUP BY grade
ORDER BY grade;

