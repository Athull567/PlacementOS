USE placementos;
-- Seed recruiter cannot log in; it only owns the demo drives.
INSERT INTO users VALUES(1,'Demo Recruiter','recruiter@demo.test','!','RECRUITER',NULL,'INACTIVE',NOW());
INSERT INTO recruiter_profiles VALUES(1,1,'HR','ABC Technologies');
INSERT INTO companies VALUES(1,1,'ABC Technologies','Embedded and software products',NULL,'APPROVED');
INSERT INTO placement_drives VALUES(1,1,'Graduate Engineer','Design and test embedded systems.',8.00,0,2027,'2027-03-31','ACTIVE',NOW()),(2,1,'Software Trainee','Java backend development.',7.00,1,2027,'2027-02-28','ACTIVE',NOW());
INSERT INTO drive_departments(drive_id,department_name) VALUES(1,'ECE'),(1,'EEE'),(1,'CSE'),(2,'CSE'),(2,'IT');
