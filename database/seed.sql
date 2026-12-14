-- Placement Drive Portal: seed data (safe to re-run; resets all portal data)
-- Run schema.sql first. Works on MySQL and TiDB Cloud.
USE campushire;

-- Clear child tables before the tables they reference. DELETE, not TRUNCATE:
-- TRUNCATE fails on a table that a foreign key points to, even when it is empty.
DELETE FROM campushire.sessions;
DELETE FROM campushire.applications;
DELETE FROM campushire.drives;
DELETE FROM campushire.users;

-- Passwords are BCrypt hashes. Plain values for the demo: admin123 (admin), pass123 (students).
INSERT INTO campushire.users (id, name, email, password, branch, role) VALUES
(1, 'Admin',        'admin@portal.com',   '$2a$10$Pi4Fgun5a2mYQ2q/DOsfzeo5c.fqP6vL7a7xvf/l5kbIf3qhVfdmq', NULL,  'ADMIN'),
(2, 'Aarav Sharma', 'aarav@student.com',  '$2a$10$BrvlOqeXISusYgh2Pt8ImeZlcVOzvCH4oW.4MXT.XfvP13d7s9VOy',  'CSE', 'STUDENT'),
(3, 'Priya Nair',   'priya@student.com',  '$2a$10$BrvlOqeXISusYgh2Pt8ImeZlcVOzvCH4oW.4MXT.XfvP13d7s9VOy',  'IT',  'STUDENT'),
(4, 'Rohan Verma',  'rohan@student.com',  '$2a$10$BrvlOqeXISusYgh2Pt8ImeZlcVOzvCH4oW.4MXT.XfvP13d7s9VOy',  'ECE', 'STUDENT');

INSERT INTO campushire.drives (id, company, role_title, branch, package_lpa, last_date, description) VALUES
(1, 'TCS',           'Software Engineer',        'CSE',  7.0,  '2027-01-31', 'Develop and maintain enterprise Java applications. Skills: Core Java, SQL, problem solving.'),
(2, 'Infosys',       'Systems Engineer',         'IT',   6.5,  '2027-02-10', 'Work on client projects across the full software lifecycle. Skills: OOP, databases, communication.'),
(3, 'Wipro',         'Project Engineer',         'CSE',  6.0,  '2027-02-15', 'Build and test web applications for global clients. Skills: Java, HTML, CSS, JavaScript.'),
(4, 'HCLTech',       'Graduate Engineer Trainee','ECE',  5.5,  '2027-02-20', 'Embedded and network engineering projects. Skills: C, networking basics, electronics.'),
(5, 'Accenture',     'Associate Software Engineer','IT', 6.5,  '2027-02-28', 'Join cloud and digital delivery teams. Skills: programming basics, SQL, teamwork.'),
(6, 'Cognizant',     'Programmer Analyst',       'CSE',  5.0,  '2027-03-05', 'Analyse requirements and write quality code. Skills: Java or Python, SQL, testing.'),
(7, 'Capgemini',     'Design Engineer',          'MECH', 4.5,  '2027-03-10', 'Mechanical design and CAD modelling for automotive clients. Skills: AutoCAD, SolidWorks.'),
(8, 'Tech Mahindra', 'Network Engineer',         'ECE',  5.0,  '2027-03-15', 'Configure and support telecom networks. Skills: TCP/IP, routing, Linux basics.');

INSERT INTO campushire.applications (id, user_id, drive_id, status, applied_on) VALUES
(1, 3, 2, 'APPLIED', '2026-12-10'),   -- Priya -> Infosys (used by the admin shortlist test)
(2, 4, 4, 'APPLIED', '2026-12-11');   -- Rohan -> HCLTech

-- New rows start at id 100. On TiDB these three give warning 1105 and pick a higher start
-- (e.g. 30002), because TiDB hands out ids in batches. Harmless: ids only need to be unique.
ALTER TABLE campushire.users        AUTO_INCREMENT = 100;
ALTER TABLE campushire.drives       AUTO_INCREMENT = 100;
ALTER TABLE campushire.applications AUTO_INCREMENT = 100;
