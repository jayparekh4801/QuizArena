CREATE TABLE players (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(50) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE quizzes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE questions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    quiz_id UUID NOT NULL REFERENCES quizzes(id),
    question_text TEXT NOT NULL,
    correct_answer VARCHAR(255) NOT NULL,
    time_limit_seconds INT NOT NULL DEFAULT 30,
    order_index INT NOT NULL
);

CREATE TABLE question_options (
    question_id UUID NOT NULL REFERENCES questions(id),
    option_text VARCHAR(255) NOT NULL
);

CREATE TABLE rooms (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    join_code VARCHAR(6) UNIQUE NOT NULL,
    host_id UUID NOT NULL REFERENCES players(id),
    quiz_id UUID NOT NULL REFERENCES quizzes(id),
    status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE room_players (
    room_id UUID NOT NULL REFERENCES rooms(id),
    player_id UUID NOT NULL REFERENCES players(id),
    PRIMARY KEY (room_id, player_id)
);

CREATE TABLE game_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    room_id UUID NOT NULL REFERENCES rooms(id),
    player_id UUID NOT NULL REFERENCES players(id),
    final_score INT NOT NULL DEFAULT 0,
    final_rank INT NOT NULL,
    completed_at TIMESTAMP DEFAULT NOW()
);
