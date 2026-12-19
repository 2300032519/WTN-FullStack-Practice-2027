-- Exercise 3: verify records in MySQL (run in MySQL Workbench or the mysql CLI)
USE studentdb;

SHOW TABLES;
DESCRIBE students;

SELECT * FROM students;
SELECT * FROM students WHERE department = 'CSE';
SELECT * FROM students WHERE marks > 80;
