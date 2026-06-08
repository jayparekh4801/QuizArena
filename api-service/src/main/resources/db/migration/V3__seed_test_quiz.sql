-- Fast test quiz (5-second timers) for automated integration tests
INSERT INTO quizzes (id, title) VALUES
    ('c1b2c3d4-e5f6-7890-abcd-ef1234567891', 'Quick Integration Test Quiz');

-- Q1
INSERT INTO questions (id, quiz_id, question_text, correct_answer, time_limit_seconds, order_index) VALUES
    ('c1000000-0000-0000-0000-000000000001', 'c1b2c3d4-e5f6-7890-abcd-ef1234567891',
     'What is 2 + 2?', '4', 5, 1);
INSERT INTO question_options (question_id, option_text) VALUES
    ('c1000000-0000-0000-0000-000000000001', '3'),
    ('c1000000-0000-0000-0000-000000000001', '4'),
    ('c1000000-0000-0000-0000-000000000001', '5'),
    ('c1000000-0000-0000-0000-000000000001', '6');

-- Q2
INSERT INTO questions (id, quiz_id, question_text, correct_answer, time_limit_seconds, order_index) VALUES
    ('c1000000-0000-0000-0000-000000000002', 'c1b2c3d4-e5f6-7890-abcd-ef1234567891',
     'What color is the sky on a clear day?', 'Blue', 5, 2);
INSERT INTO question_options (question_id, option_text) VALUES
    ('c1000000-0000-0000-0000-000000000002', 'Red'),
    ('c1000000-0000-0000-0000-000000000002', 'Blue'),
    ('c1000000-0000-0000-0000-000000000002', 'Green'),
    ('c1000000-0000-0000-0000-000000000002', 'Yellow');

-- Q3
INSERT INTO questions (id, quiz_id, question_text, correct_answer, time_limit_seconds, order_index) VALUES
    ('c1000000-0000-0000-0000-000000000003', 'c1b2c3d4-e5f6-7890-abcd-ef1234567891',
     'How many sides does a triangle have?', '3', 5, 3);
INSERT INTO question_options (question_id, option_text) VALUES
    ('c1000000-0000-0000-0000-000000000003', '2'),
    ('c1000000-0000-0000-0000-000000000003', '3'),
    ('c1000000-0000-0000-0000-000000000003', '4'),
    ('c1000000-0000-0000-0000-000000000003', '5');