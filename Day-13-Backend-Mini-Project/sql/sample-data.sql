-- Sample data (the same data the services load by themselves when their database is empty).
-- INSERT IGNORE: running this script twice, or after the services loaded their data, does no harm.

USE studentdb_ms2;
INSERT IGNORE INTO departments (department_id, name) VALUES (1, 'CSE'), (2, 'ECE'), (3, 'IT');
INSERT IGNORE INTO students (student_id, student_name, email, department_id) VALUES
    (1, 'Anitha Reddy', 'anitha@example.com', 1),
    (2, 'Ravi Kumar',   'ravi@example.com',   2),
    (3, 'Suresh Babu',  'suresh@example.com', 3),
    (4, 'Priya Sharma', 'priya@example.com',  1),
    (5, 'Kiran Teja',   'kiran@example.com',  2),
    (6, 'Divya Sree',   'divya@example.com',  1);

USE coursedb_ms2;
INSERT IGNORE INTO courses (course_id, course_name, credits, department_id) VALUES
    (1, 'Java Programming',    4, 1),
    (2, 'DBMS',                3, 1),
    (3, 'Digital Electronics', 3, 2),
    (4, 'Web Technologies',    3, 3),
    (5, 'Data Structures',     4, 1);

USE marksdb_ms2;
INSERT IGNORE INTO marks (marks_id, student_id, course_id, marks) VALUES
    (1, 1, 1, 88), (2, 1, 2, 92), (3, 1, 5, 79),
    (4, 2, 3, 72),
    (5, 3, 4, 65),
    (6, 4, 1, 91), (7, 4, 2, 85),
    (8, 5, 3, 78),
    (9, 6, 1, 95), (10, 6, 5, 90);
