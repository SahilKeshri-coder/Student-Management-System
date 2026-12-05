-- Reference schema based on the phpMyAdmin screenshots.
-- Existing database/tables should be retained; do not run DROP statements.

CREATE DATABASE IF NOT EXISTS student_management;
USE student_management;

CREATE TABLE IF NOT EXISTS students (
    id INT NOT NULL PRIMARY KEY,
    Name VARCHAR(100) NOT NULL,
    Email VARCHAR(100) NOT NULL,
    Phone VARCHAR(15) NOT NULL,
    Course VARCHAR(50) NOT NULL,
    Semester INT NOT NULL,
    City VARCHAR(50) NOT NULL,
    Cgpa DECIMAL(3,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    Name VARCHAR(100) NULL,
    Subject VARCHAR(100) NOT NULL,
    Total_classes INT NOT NULL,
    Attended_classes INT NOT NULL,
    Attendance_percentage DECIMAL(5,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS marks (
    Id INT NOT NULL,
    Name VARCHAR(100) NOT NULL,
    Subject VARCHAR(100) NOT NULL,
    Internal_marks DECIMAL(5,2) NOT NULL,
    External_marks DECIMAL(5,2) NOT NULL,
    Total_marks DECIMAL(5,2) NOT NULL
);
