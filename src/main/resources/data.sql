INSERT INTO users (email, password)
VALUES ('alice@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5cruHhZg4vCq70gWfM0Pf5/7E4wHy'),
       ('bob@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5cruHhZg4vCq70gWfM0Pf5/7E4wHy');

INSERT INTO profiles (user_id, full_name, bio, location)
SELECT id, 'Alice Mentor', 'I love teaching guitar and design', 'Remote'
FROM users WHERE email = 'alice@example.com';
INSERT INTO profiles (user_id, full_name, bio, location)
SELECT id, 'Bob Developer', 'Backend engineer learning creative skills', 'NYC'
FROM users WHERE email = 'bob@example.com';

INSERT INTO user_skills (user_id, name, category, proficiency, direction)
SELECT id, 'Guitar', 'Music', 'EXPERT', 'TEACH' FROM users WHERE email = 'alice@example.com';
INSERT INTO user_skills (user_id, name, category, proficiency, direction)
SELECT id, 'UI Design', 'Design', 'INTERMEDIATE', 'TEACH' FROM users WHERE email = 'alice@example.com';
INSERT INTO user_skills (user_id, name, category, proficiency, direction)
SELECT id, 'Java', 'Software', 'EXPERT', 'TEACH' FROM users WHERE email = 'bob@example.com';
INSERT INTO user_skills (user_id, name, category, proficiency, direction)
SELECT id, 'Guitar', 'Music', 'BEGINNER', 'LEARN' FROM users WHERE email = 'bob@example.com';
INSERT INTO user_skills (user_id, name, category, proficiency, direction)
SELECT id, 'Java', 'Software', 'INTERMEDIATE', 'LEARN' FROM users WHERE email = 'alice@example.com';
