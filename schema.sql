CREATE DATABASE student_db;
USE student_db;

CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    marks DOUBLE NOT NULL
);

INSERT INTO students (name, department, marks) VALUES
('Ananya', 'AI & ML', 88.5),
('Karthik', 'AI & ML', 92.0),
('Priya', 'CSE', 85.0);
