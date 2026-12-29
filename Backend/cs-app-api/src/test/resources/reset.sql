SET REFERENTIAL_INTEGRITY FALSE;
TRUNCATE TABLE member RESTART IDENTITY;
TRUNCATE TABLE category RESTART IDENTITY;
TRUNCATE TABLE question RESTART IDENTITY;
TRUNCATE TABLE question_like RESTART IDENTITY;
TRUNCATE TABLE question_bookmark RESTART IDENTITY;
TRUNCATE TABLE answer RESTART IDENTITY;
TRUNCATE TABLE answer_like RESTART IDENTITY;
TRUNCATE TABLE interview RESTART IDENTITY;
TRUNCATE TABLE interview_play_history RESTART IDENTITY;
TRUNCATE TABLE interview_solve_history RESTART IDENTITY;
TRUNCATE TABLE quiz RESTART IDENTITY;
TRUNCATE TABLE quiz_play_history RESTART IDENTITY;
TRUNCATE TABLE quiz_solve_history RESTART IDENTITY;
TRUNCATE TABLE chat_gpt_history RESTART IDENTITY;
TRUNCATE TABLE naver_clova_history RESTART IDENTITY;
TRUNCATE TABLE aws_s3_history RESTART IDENTITY;
SET REFERENTIAL_INTEGRITY TRUE;

INSERT INTO member (email, provider, role, nickname, fcm_token, level, exp, is_leave, created_at, updated_at) VALUES
('tester1@example.com', 'GOOGLE', 'ROLE_USER', 'tester1', 'fcm-1', 1, 0, FALSE, 1700000001, 1700000001),
('tester2@example.com', 'KAKAO', 'ROLE_USER', 'tester2', 'fcm-2', 1, 0, FALSE, 1700000002, 1700000002);
INSERT INTO category (name) VALUES ('네트워크'), ('운영체제');
INSERT INTO question (member_id, category_id, title, is_deleted, created_at, updated_at) VALUES
(1, 1, '질문1', FALSE, 1700000101, 1700000101),
(2, 1, '질문2', FALSE, 1700000102, 1700000102);
INSERT INTO answer (member_id, question_id, content, is_deleted, created_at, updated_at) VALUES
(2, 1, '답변1', FALSE, 1700000201, 1700000201);
INSERT INTO interview (member_id, category_id, title, content, created_at, updated_at) VALUES
(1, 1, '면접1', '모범답안1', 1700000301, 1700000301),
(1, 1, '면접2', '모범답안2', 1700000302, 1700000302),
(1, 2, '면접3', '모범답안3', 1700000303, 1700000303),
(1, 2, '면접4', '모범답안4', 1700000304, 1700000304);
INSERT INTO quiz (question, answer, comment) VALUES
('q1', TRUE, 'c'), ('q2', TRUE, 'c'), ('q3', TRUE, 'c'), ('q4', TRUE, 'c'), ('q5', TRUE, 'c'), ('q6', TRUE, 'c'),
('q7', TRUE, 'c'), ('q8', TRUE, 'c'), ('q9', TRUE, 'c'), ('q10', TRUE, 'c'), ('q11', TRUE, 'c');
