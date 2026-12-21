-- Exercise 3: each service has its OWN database
SHOW DATABASES LIKE '%_ms';
-- expected: coursedb_ms, marksdb_ms, studentdb_ms

USE studentdb_ms;  SHOW TABLES;  SELECT * FROM students;  SELECT * FROM departments;
USE coursedb_ms;   SHOW TABLES;  SELECT * FROM courses;
USE marksdb_ms;    SHOW TABLES;  SELECT * FROM marks;
