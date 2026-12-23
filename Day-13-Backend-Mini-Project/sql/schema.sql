-- Database scripts for the Student Management microservices (MySQL 8).
-- The services create these tables automatically (spring.jpa.hibernate.ddl-auto=update);
-- this script is the same structure, for documentation and for a manual set-up.
-- One database per microservice.

CREATE DATABASE IF NOT EXISTS studentdb_ms2;
CREATE DATABASE IF NOT EXISTS coursedb_ms2;
CREATE DATABASE IF NOT EXISTS marksdb_ms2;

-- ------------------------------------------------------------ Student Service
USE studentdb_ms2;

CREATE TABLE IF NOT EXISTS departments (
    department_id BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS students (
    student_id    BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_name  VARCHAR(255) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    department_id BIGINT       NOT NULL   -- id only: departments are in the same service, but no FK is declared in the entity
);

-- ------------------------------------------------------------ Course Service
USE coursedb_ms2;

CREATE TABLE IF NOT EXISTS courses (
    course_id     BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    course_name   VARCHAR(255) NOT NULL,
    credits       INT          NOT NULL,
    department_id BIGINT       NOT NULL   -- id of a department that lives in the Student Service's database
);

-- ------------------------------------------------------------ Marks Service
USE marksdb_ms2;

CREATE TABLE IF NOT EXISTS marks (
    marks_id   BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,           -- id of a student in the Student Service's database
    course_id  BIGINT NOT NULL,           -- id of a course in the Course Service's database
    marks      DOUBLE NOT NULL,
    UNIQUE KEY uk_student_course (student_id, course_id)
);

CREATE TABLE IF NOT EXISTS registered_students (   -- filled from Kafka events
    id              BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_id      BIGINT NOT NULL UNIQUE,
    student_name    VARCHAR(255),
    department_name VARCHAR(255),
    registered_at   VARCHAR(255),
    received_at     VARCHAR(255)
);
