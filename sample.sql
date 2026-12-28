USE college;
INSERT INTO departments(id,name,hod,block) VALUES
(1,'Computer Science','R. Kumar','A'),(2,'Electronics','S. Uma','B'),(3,'Mathematics','V. Dev','C');
INSERT INTO courses(code,title,credits,semester,room,capacity,department_id) VALUES
('KCE101', 'Web Application Development', 3, 2, 'A101', 40, 1),
('KCE102', 'Operating Systems', 4, 3, 'A102', 41, 1),
('KCE103', 'Data Structures', 3, 4, 'A103', 42, 1),
('KCE104', 'Java Programming', 4, 5, 'A104', 43, 1),
('KCE105', 'Digital Circuits', 3, 6, 'B105', 44, 2),
('KCE106', 'Signal Processing', 4, 2, 'B106', 45, 2),
('KCE107', 'Microcontrollers', 3, 3, 'B107', 46, 2),
('KCE108', 'Embedded Systems', 4, 4, 'B108', 47, 2),
('KCE109', 'Linear Algebra', 3, 5, 'C109', 48, 3),
('KCE110', 'Probability', 4, 6, 'C110', 49, 3),
('KCE111', 'Numerical Methods', 3, 2, 'C111', 50, 3),
('KCE112', 'Graph Theory', 4, 3, 'C112', 51, 3);
