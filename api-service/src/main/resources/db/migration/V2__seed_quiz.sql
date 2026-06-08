INSERT INTO quizzes (id, title) VALUES
    ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'General Knowledge');

-- Q1: Capital of France
INSERT INTO questions (id, quiz_id, question_text, correct_answer, time_limit_seconds, order_index) VALUES
    ('q1000000-0000-0000-0000-000000000001', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
     'What is the capital of France?', 'Paris', 30, 1);
INSERT INTO question_options (question_id, option_text) VALUES
    ('q1000000-0000-0000-0000-000000000001', 'London'),
    ('q1000000-0000-0000-0000-000000000001', 'Paris'),
    ('q1000000-0000-0000-0000-000000000001', 'Berlin'),
    ('q1000000-0000-0000-0000-000000000001', 'Madrid');

-- Q2: Planets in solar system
INSERT INTO questions (id, quiz_id, question_text, correct_answer, time_limit_seconds, order_index) VALUES
    ('q1000000-0000-0000-0000-000000000002', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
     'How many planets are in our solar system?', '8', 20, 2);
INSERT INTO question_options (question_id, option_text) VALUES
    ('q1000000-0000-0000-0000-000000000002', '7'),
    ('q1000000-0000-0000-0000-000000000002', '8'),
    ('q1000000-0000-0000-0000-000000000002', '9'),
    ('q1000000-0000-0000-0000-000000000002', '10');

-- Q3: Largest ocean
INSERT INTO questions (id, quiz_id, question_text, correct_answer, time_limit_seconds, order_index) VALUES
    ('q1000000-0000-0000-0000-000000000003', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
     'What is the largest ocean on Earth?', 'Pacific Ocean', 25, 3);
INSERT INTO question_options (question_id, option_text) VALUES
    ('q1000000-0000-0000-0000-000000000003', 'Atlantic Ocean'),
    ('q1000000-0000-0000-0000-000000000003', 'Indian Ocean'),
    ('q1000000-0000-0000-0000-000000000003', 'Pacific Ocean'),
    ('q1000000-0000-0000-0000-000000000003', 'Arctic Ocean');

-- Q4: Speed of light
INSERT INTO questions (id, quiz_id, question_text, correct_answer, time_limit_seconds, order_index) VALUES
    ('q1000000-0000-0000-0000-000000000004', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
     'What is the speed of light (approx)?', '300,000 km/s', 30, 4);
INSERT INTO question_options (question_id, option_text) VALUES
    ('q1000000-0000-0000-0000-000000000004', '150,000 km/s'),
    ('q1000000-0000-0000-0000-000000000004', '300,000 km/s'),
    ('q1000000-0000-0000-0000-000000000004', '450,000 km/s'),
    ('q1000000-0000-0000-0000-000000000004', '600,000 km/s');

-- Q5: Boiling point of water
INSERT INTO questions (id, quiz_id, question_text, correct_answer, time_limit_seconds, order_index) VALUES
    ('q1000000-0000-0000-0000-000000000005', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890',
     'At what temperature does water boil at sea level?', '100°C', 20, 5);
INSERT INTO question_options (question_id, option_text) VALUES
    ('q1000000-0000-0000-0000-000000000005', '90°C'),
    ('q1000000-0000-0000-0000-000000000005', '100°C'),
    ('q1000000-0000-0000-0000-000000000005', '110°C'),
    ('q1000000-0000-0000-0000-000000000005', '120°C');
