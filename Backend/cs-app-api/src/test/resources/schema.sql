CREATE TABLE IF NOT EXISTS "answer"
(
    "id"          INTEGER      NOT NULL AUTO_INCREMENT,
    "created_at"  INTEGER DEFAULT NULL,
    "updated_at"  INTEGER DEFAULT NULL,
    "content"     varchar(200) NOT NULL,
    "is_deleted"  BOOLEAN       NOT NULL,
    "member_id"   INTEGER      NOT NULL,
    "question_id" INTEGER     NOT NULL
    );

-- 테이블 coredb.answer_like 구조 내보내기
CREATE TABLE IF NOT EXISTS "answer_like"
(
    "id"         INTEGER NOT NULL AUTO_INCREMENT,
    "created_at" BIGINT DEFAULT NULL,
    "updated_at" BIGINT DEFAULT NULL,
    "answer_id"  INTEGER NOT NULL,
    "member_id"  INTEGER NOT NULL
);

-- 테이블 coredb.category 구조 내보내기
CREATE TABLE IF NOT EXISTS "category"
(
    "id"   INTEGER     NOT NULL AUTO_INCREMENT,
    "name" varchar(50) NOT NULL
    );

INSERT INTO "category" ("id", "name")
VALUES (1, '네트워크'),
       (2, '운영체제'),
       (3, '데이터베이스'),
       (4, '자료구조'),
       (5, '프로그래밍언어'),
       (6, '디자인패턴');
-- 테이블 coredb.chat_gpt_history 구조 내보내기
CREATE TABLE IF NOT EXISTS "chat_gpt_history"
(
    "id"                INTEGER      NOT NULL AUTO_INCREMENT,
    "created_at"        BIGINT DEFAULT NULL,
    "updated_at"        BIGINT DEFAULT NULL,
    "completion_tokens" INTEGER      NOT NULL,
    "content"           varchar(255) NOT NULL,
    "message"           varchar(255) NOT NULL,
    "prompt_tokens"     INTEGER     NOT NULL,
    "total_tokens"      INTEGER      NOT NULL
    );

INSERT INTO "chat_gpt_history" ("id", "created_at", "updated_at", "completion_tokens", "content"
                               , "message", "prompt_tokens", "total_tokens")
VALUES (1, 1682037005, 1682037005, 36, '안녕하세요'
       , '안녕하세요! 저는 인공지능 어시스턴트입니다. 무엇을 도와드릴까요?', 13, 49);
-- 테이블 coredb.interview 구조 내보내기
CREATE TABLE IF NOT EXISTS "interview"
(
    "id"          INTEGER      NOT NULL AUTO_INCREMENT,
    "created_at"  BIGINT DEFAULT NULL,
    "updated_at"  BIGINT DEFAULT NULL,
    "content"     varchar(600) NOT NULL,
    "title"       varchar(200) NOT NULL,
    "category_id" INTEGER      NOT NULL,
    "member_id"   INTEGER      NOT NULL
    );

-- 테이블 coredb.interview_play_history 구조 내보내기
CREATE TABLE IF NOT EXISTS "interview_play_history"
(
    "id"         INTEGER NOT NULL AUTO_INCREMENT,
    "created_at" BIGINT DEFAULT NULL,
    "updated_at" BIGINT DEFAULT NULL,
    "member_id"  INTEGER NOT NULL
);

-- 테이블 coredb.interview_solve_history 구조 내보내기
CREATE TABLE IF NOT EXISTS "interview_solve_history"
(
    "id"                        INTEGER      NOT NULL AUTO_INCREMENT,
    "is_correct"                BOOLEAN       NOT NULL,
    "member_answer"             varchar(500) NOT NULL,
    "facial_score"              INTEGER      NOT NULL,
    "interview_id"              INTEGER      NOT NULL,
    "interview_play_history_id" INTEGER      NOT NULL
    );

-- 테이블 coredb.member 구조 내보내기
CREATE TABLE IF NOT EXISTS "member"
(
    "id"         INTEGER      NOT NULL AUTO_INCREMENT,
    "profile_img" varchar(200),
    "created_at" BIGINT DEFAULT NULL,
    "updated_at" BIGINT DEFAULT NULL,
    "email"      varchar(50)  NOT NULL,
    "exp"        INTEGER      NOT NULL,
    "fcm_token"  varchar(200) NULL,
    "is_leave"   BOOLEAN      NOT NULL,
    "level"      INTEGER      NOT NULL,
    "nickname"   varchar(50)  NOT NULL,
    "provider"   varchar(50)  NOT NULL,
    "role"       varchar(50)  NOT NULL
    );

INSERT INTO "member" ("id", "profile_img", "created_at", "updated_at", "email", "exp"
                     , "fcm_token", "is_leave", "level", "nickname"
                     , "provider", "role")
VALUES (1, 'https://s3.profileimage.com', 1681949307, 1681949307, 'rigizer@gmail.com', 50
       , 'fIJP1A4CSMqznr9F3l0l8t:APA91bHxFF6uVqxzeVOnDjJkamMHsPIp8LF', 0, 2, '코드스피드'
       , 1, 0),
       (2, 'https://s3.profileimage.com', 1681949307, 1681949307, 'ssafy8th.gumi@gmail.com', 50
       , 'fIJP1A4CSMqznr9F3l0l8t:APA91bHxFF6uVqxzeVOnDjJkamMHsPIp8LF', 0, 2, '싸피'
       , 0, 0);
-- 테이블 coredb.question 구조 내보내기
CREATE TABLE IF NOT EXISTS "question"
(
    "id"          INTEGER      NOT NULL AUTO_INCREMENT,
    "created_at"  BIGINT DEFAULT NULL,
    "updated_at"  BIGINT DEFAULT NULL,
    "is_deleted"  BOOLEAN       NOT NULL,
    "title"       varchar(200) NOT NULL,
    "category_id" INTEGER     NOT NULL,
    "member_id"   INTEGER     NOT NULL
    );

INSERT INTO "question" ("id", "created_at", "updated_at", "is_deleted", "title"
                       , "category_id", "member_id")
VALUES (1, 1681949307, 1681949307, 0, '1번 질문'
       , 1, 1),
       (2, 1681949308, 1681949308, 0, '2번 질문'
       , 2, 1),
       (3, 1681949309, 1681949309, 1, '3번 질문'
       , 3, 1),
       (4, 1681949310, 1681949310, 0, '4번 질문'
       , 3, 2),
       (5, 1681949311, 1681949311, 0, '5번 질문'
       , 4, 2),
       (6, 1681949312, 1681949312, 0, '6번 질문'
       , 5, 2),
       (7, 1681949313, 1681949313, 1, '7번 질문'
       , 6, 2),
       (8, 1681949314, 1681949314, 1, '8번 질문'
       , 6, 2);
-- 테이블 coredb.question_bookmark 구조 내보내기
CREATE TABLE IF NOT EXISTS "question_bookmark"
(
    "id"          INTEGER NOT NULL AUTO_INCREMENT,
    "created_at"  BIGINT DEFAULT NULL,
    "updated_at"  BIGINT DEFAULT NULL,
    "member_id"   INTEGER NOT NULL,
    "question_id" INTEGER NOT NULL
);

-- 테이블 coredb.question_like 구조 내보내기
CREATE TABLE IF NOT EXISTS "question_like"
(
    "id"          INTEGER NOT NULL AUTO_INCREMENT,
    "created_at"  BIGINT DEFAULT NULL,
    "updated_at"  BIGINT DEFAULT NULL,
    "member_id"   INTEGER NOT NULL,
    "question_id" INTEGER NOT NULL
);

INSERT INTO "question_like" ("id", "created_at", "updated_at", "member_id", "question_id")
VALUES (1, 1681949307, 1681949307, 1, 1),
       (2, 1681949308, 1681949308, 2, 1),
       (3, 1681949309, 1681949309, 1, 2),
       (4, 1681949310, 1681949310, 2, 2),
       (5, 1681949311, 1681949311, 1, 3),
       (6, 1681949312, 1681949312, 2, 3);
-- 테이블 coredb.quiz 구조 내보내기
CREATE TABLE IF NOT EXISTS "quiz"
(
    "id"       INTEGER      NOT NULL AUTO_INCREMENT,
    "answer"   BOOLEAN       NOT NULL,
    "comment"  varchar(200) NOT NULL,
    "question" varchar(200) NOT NULL
    );

-- 테이블 coredb.quiz_play_history 구조 내보내기
CREATE TABLE IF NOT EXISTS "quiz_play_history"
(
    "id"         INTEGER NOT NULL AUTO_INCREMENT,
    "created_at" BIGINT DEFAULT NULL,
    "updated_at" BIGINT DEFAULT NULL,
    "member_id"  INTEGER NOT NULL
);

-- 테이블 coredb.quiz_solve_history 구조 내보내기
CREATE TABLE IF NOT EXISTS "quiz_solve_history"
(
    "id"                INTEGER NOT NULL AUTO_INCREMENT,
    "is_correct"        BOOLEAN  NOT NULL,
    "quiz"              INTEGER NOT NULL,
    "quiz_play_history" INTEGER NOT NULL
);
-- 테이블 coredb.term 구조 내보내기
CREATE TABLE IF NOT EXISTS "term"
(
    "id"      INTEGER      NOT NULL AUTO_INCREMENT,
    "content" varchar(500) NOT NULL,
    "title"   varchar(200) NOT NULL
    );

-- 테이블 coredb.aws_s3_history 구조 내보내기
CREATE TABLE IF NOT EXISTS "aws_s3_history"
(
    "id"            INTEGER         NOT NULL AUTO_INCREMENT,
    "file_url"      varchar(600)    NOT NULL,
    "content_type"  varchar(200)    NOT NULL,
    "size"          BIGINT          NOT NULL,
    "name"          varchar(200)    NOT NULL,
    "extension"     varchar(200)    NOT NULL,
    "created_at"  BIGINT DEFAULT NULL,
    "updated_at"  BIGINT DEFAULT NULL
    );

-- 테이블 coredb.naver_clova_history 구조 내보내기
CREATE TABLE IF NOT EXISTS "naver_clova_history"
(
    "id"        INTEGER         NOT NULL AUTO_INCREMENT,
    "content"   varchar(600)    NOT NULL,
    "name"      varchar(200)    NOT NULL,
    "created_at"  BIGINT DEFAULT NULL,
    "updated_at"  BIGINT DEFAULT NULL
);
