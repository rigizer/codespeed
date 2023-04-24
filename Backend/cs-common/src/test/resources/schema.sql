CREATE SCHEMA IF NOT EXISTS coredb;
USE coredb;

CREATE TABLE IF NOT EXISTS `answer` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `created_at` bigint(20) DEFAULT NULL,
    `updated_at` bigint(20) DEFAULT NULL,
    `content` varchar(200) NOT NULL,
    `is_deleted` bit(1) NOT NULL,
    `member_id` int(11) NOT NULL,
    `question_id` int(11) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKn2sp5pa6h0u2kixjl2r4vfluf` (`member_id`),
    KEY `FK8frr4bcabmmeyyu60qt7iiblo` (`question_id`),
    CONSTRAINT `FK8frr4bcabmmeyyu60qt7iiblo` FOREIGN KEY (`question_id`) REFERENCES `question` (`id`),
    CONSTRAINT `FKn2sp5pa6h0u2kixjl2r4vfluf` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.answer:~0 rows (대략적) 내보내기
DELETE FROM `answer`;

-- 테이블 coredb.answer_like 구조 내보내기
CREATE TABLE IF NOT EXISTS `answer_like` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `created_at` bigint(20) DEFAULT NULL,
    `updated_at` bigint(20) DEFAULT NULL,
    `answer_id` int(11) NOT NULL,
    `member_id` int(11) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKl7pr13s181idjq8qw2csdc8u9` (`answer_id`),
    KEY `FKljuc1d5xxe3h9eaafafyd83s9` (`member_id`),
    CONSTRAINT `FKl7pr13s181idjq8qw2csdc8u9` FOREIGN KEY (`answer_id`) REFERENCES `answer` (`id`),
    CONSTRAINT `FKljuc1d5xxe3h9eaafafyd83s9` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.answer_like:~0 rows (대략적) 내보내기
DELETE FROM `answer_like`;

-- 테이블 coredb.category 구조 내보내기
CREATE TABLE IF NOT EXISTS `category` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `name` varchar(50) NOT NULL,
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.category:~6 rows (대략적) 내보내기
DELETE FROM `category`;
INSERT INTO `category` (`id`, `name`) VALUES
                                          (1, '네트워크'),
                                          (2, '운영체제'),
                                          (3, '데이터베이스'),
                                          (4, '자료구조'),
                                          (5, '프로그래밍언어'),
                                          (6, '디자인패턴');

-- 테이블 coredb.chat_gpt_history 구조 내보내기
CREATE TABLE IF NOT EXISTS `chat_gpt_history` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `created_at` bigint(20) DEFAULT NULL,
    `updated_at` bigint(20) DEFAULT NULL,
    `completion_tokens` int(11) NOT NULL,
    `content` varchar(255) NOT NULL,
    `message` varchar(255) NOT NULL,
    `prompt_tokens` int(11) NOT NULL,
    `total_tokens` int(11) NOT NULL,
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.chat_gpt_history:~1 rows (대략적) 내보내기
DELETE FROM `chat_gpt_history`;
INSERT INTO `chat_gpt_history` (`id`, `created_at`, `updated_at`, `completion_tokens`, `content`, `message`, `prompt_tokens`, `total_tokens`) VALUES
    (1, 1682037005, 1682037005, 36, '안녕하세요', '안녕하세요! 저는 인공지능 어시스턴트입니다. 무엇을 도와드릴까요?', 13, 49);

-- 테이블 coredb.interview 구조 내보내기
CREATE TABLE IF NOT EXISTS `interview` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `created_at` bigint(20) DEFAULT NULL,
    `updated_at` bigint(20) DEFAULT NULL,
    `content` varchar(200) NOT NULL,
    `title` varchar(200) NOT NULL,
    `category_id` int(11) NOT NULL,
    `member_id` int(11) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKn5q52vo8srn7yf36cg09rb2or` (`category_id`),
    KEY `FKo1yfo517hvyur0vaob71avvls` (`member_id`),
    CONSTRAINT `FKn5q52vo8srn7yf36cg09rb2or` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`),
    CONSTRAINT `FKo1yfo517hvyur0vaob71avvls` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.interview:~0 rows (대략적) 내보내기
DELETE FROM `interview`;

-- 테이블 coredb.interview_play_history 구조 내보내기
CREATE TABLE IF NOT EXISTS `interview_play_history` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `created_at` bigint(20) DEFAULT NULL,
    `updated_at` bigint(20) DEFAULT NULL,
    `member_id` int(11) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKb5klkjtvoot1awtyg20qpimdg` (`member_id`),
    CONSTRAINT `FKb5klkjtvoot1awtyg20qpimdg` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.interview_play_history:~0 rows (대략적) 내보내기
DELETE FROM `interview_play_history`;

-- 테이블 coredb.interview_solve_history 구조 내보내기
CREATE TABLE IF NOT EXISTS `interview_solve_history` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `is_correct` bit(1) NOT NULL,
    `member_answer` varchar(500) NOT NULL,
    `interview_id` int(11) NOT NULL,
    `interview_play_history_id` int(11) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKmt08trkq4827u0mb6pfpaho6a` (`interview_id`),
    KEY `FKbmyhvkqw1qe4w2053v0y1ua5v` (`interview_play_history_id`),
    CONSTRAINT `FKbmyhvkqw1qe4w2053v0y1ua5v` FOREIGN KEY (`interview_play_history_id`) REFERENCES `interview_play_history` (`id`),
    CONSTRAINT `FKmt08trkq4827u0mb6pfpaho6a` FOREIGN KEY (`interview_id`) REFERENCES `interview` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.interview_solve_history:~0 rows (대략적) 내보내기
DELETE FROM `interview_solve_history`;

-- 테이블 coredb.member 구조 내보내기
CREATE TABLE IF NOT EXISTS `member` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `created_at` bigint(20) DEFAULT NULL,
    `updated_at` bigint(20) DEFAULT NULL,
    `email` varchar(50) NOT NULL,
    `exp` int(11) NOT NULL,
    `fcm_token` varchar(200) NOT NULL,
    `is_leave` bit(1) NOT NULL,
    `level` int(11) NOT NULL,
    `name` varchar(50) NOT NULL,
    `nickname` varchar(50) NOT NULL,
    `provider` smallint(6) NOT NULL,
    `role` smallint(6) NOT NULL,
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.member:~2 rows (대략적) 내보내기
DELETE FROM `member`;
INSERT INTO `member` (`id`, `created_at`, `updated_at`, `email`, `exp`, `fcm_token`, `is_leave`, `level`, `name`, `nickname`, `provider`, `role`) VALUES
                                                                                                                                                      (1, 1681949307, 1681949307, 'rigizer@gmail.com', 50, 'fIJP1A4CSMqznr9F3l0l8t:APA91bHxFF6uVqxzeVOnDjJkamMHsPIp8LF', b'0', 2, '한재용', '코드스피드', 1, 0),
                                                                                                                                                      (2, 1681949307, 1681949307, 'ssafy8th.gumi@gmail.com', 50, 'fIJP1A4CSMqznr9F3l0l8t:APA91bHxFF6uVqxzeVOnDjJkamMHsPIp8LF', b'0', 2, '한싸피', '싸피', 0, 0);

-- 테이블 coredb.question 구조 내보내기
CREATE TABLE IF NOT EXISTS `question` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `created_at` bigint(20) DEFAULT NULL,
    `updated_at` bigint(20) DEFAULT NULL,
    `is_deleted` bit(1) NOT NULL,
    `title` varchar(200) NOT NULL,
    `category_id` int(11) NOT NULL,
    `member_id` int(11) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FK7jaqbm9p4prg7n91dd1uabrvj` (`category_id`),
    KEY `FK1nuuke7olg7b9fkyp2ba9d5bx` (`member_id`),
    CONSTRAINT `FK1nuuke7olg7b9fkyp2ba9d5bx` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`),
    CONSTRAINT `FK7jaqbm9p4prg7n91dd1uabrvj` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.question:~8 rows (대략적) 내보내기
DELETE FROM `question`;
INSERT INTO `question` (`id`, `created_at`, `updated_at`, `is_deleted`, `title`, `category_id`, `member_id`) VALUES
                                                                                                                 (1, 1681949307, 1681949307, b'0', '1번 질문', 1, 1),
                                                                                                                 (2, 1681949308, 1681949308, b'0', '2번 질문', 2, 1),
                                                                                                                 (3, 1681949309, 1681949309, b'1', '3번 질문', 3, 1),
                                                                                                                 (4, 1681949310, 1681949310, b'0', '4번 질문', 3, 2),
                                                                                                                 (5, 1681949311, 1681949311, b'0', '5번 질문', 4, 2),
                                                                                                                 (6, 1681949312, 1681949312, b'0', '6번 질문', 5, 2),
                                                                                                                 (7, 1681949313, 1681949313, b'1', '7번 질문', 6, 2),
                                                                                           (8, 1681949314, 1681949314, b'1', '8번 질문', 6, 2);

-- 테이블 coredb.question_bookmark 구조 내보내기
CREATE TABLE IF NOT EXISTS `question_bookmark` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `created_at` bigint(20) DEFAULT NULL,
    `updated_at` bigint(20) DEFAULT NULL,
    `member_id` int(11) NOT NULL,
    `question_id` int(11) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKhej82p3lw904rqrjelurih962` (`member_id`),
    KEY `FKbuu5pj1eomd2jodi7shbpvuck` (`question_id`),
    CONSTRAINT `FKbuu5pj1eomd2jodi7shbpvuck` FOREIGN KEY (`question_id`) REFERENCES `question` (`id`),
    CONSTRAINT `FKhej82p3lw904rqrjelurih962` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.question_bookmark:~0 rows (대략적) 내보내기
DELETE FROM `question_bookmark`;

-- 테이블 coredb.question_like 구조 내보내기
CREATE TABLE IF NOT EXISTS `question_like` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `created_at` bigint(20) DEFAULT NULL,
    `updated_at` bigint(20) DEFAULT NULL,
    `member_id` int(11) NOT NULL,
    `question_id` int(11) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKgvos5xh9cd0wk4gnbppg10npg` (`member_id`),
    KEY `FKs5teb9wq80su5rgpfhw2upv5q` (`question_id`),
    CONSTRAINT `FKgvos5xh9cd0wk4gnbppg10npg` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`),
    CONSTRAINT `FKs5teb9wq80su5rgpfhw2upv5q` FOREIGN KEY (`question_id`) REFERENCES `question` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.question_like:~6 rows (대략적) 내보내기
DELETE FROM `question_like`;
INSERT INTO `question_like` (`id`, `created_at`, `updated_at`, `member_id`, `question_id`) VALUES
                                                                                               (1, 1681949307, 1681949307, 1, 1),
                                                                                               (2, 1681949308, 1681949308, 2, 1),
                                                                                               (3, 1681949309, 1681949309, 1, 2),
                                                                                               (4, 1681949310, 1681949310, 2, 2),
                                                                                               (5, 1681949311, 1681949311, 1, 3),
                                                                                               (6, 1681949312, 1681949312, 2, 3);

-- 테이블 coredb.quiz 구조 내보내기
CREATE TABLE IF NOT EXISTS `quiz` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `answer` bit(1) NOT NULL,
    `comment` varchar(200) NOT NULL,
    `question` varchar(200) NOT NULL,
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.quiz:~0 rows (대략적) 내보내기
DELETE FROM `quiz`;

-- 테이블 coredb.quiz_play_history 구조 내보내기
CREATE TABLE IF NOT EXISTS `quiz_play_history` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `created_at` bigint(20) DEFAULT NULL,
    `updated_at` bigint(20) DEFAULT NULL,
    `member_id` int(11) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKn1duq2hykbq13x7ng969xgp93` (`member_id`),
    CONSTRAINT `FKn1duq2hykbq13x7ng969xgp93` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.quiz_play_history:~0 rows (대략적) 내보내기
DELETE FROM `quiz_play_history`;

-- 테이블 coredb.quiz_solve_history 구조 내보내기
CREATE TABLE IF NOT EXISTS `quiz_solve_history` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `is_correct` bit(1) NOT NULL,
    `quiz` int(11) NOT NULL,
    `quiz_play_history` int(11) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKsh1xwggbvi7qcs1d379d0x1tv` (`quiz`),
    KEY `FKrkqj9hdb504t24j0x1feoknym` (`quiz_play_history`),
    CONSTRAINT `FKrkqj9hdb504t24j0x1feoknym` FOREIGN KEY (`quiz_play_history`) REFERENCES `quiz_play_history` (`id`),
    CONSTRAINT `FKsh1xwggbvi7qcs1d379d0x1tv` FOREIGN KEY (`quiz`) REFERENCES `quiz` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 테이블 데이터 coredb.quiz_solve_history:~0 rows (대략적) 내보내기
DELETE FROM `quiz_solve_history`;

-- 테이블 coredb.term 구조 내보내기
CREATE TABLE IF NOT EXISTS `term` (
    `id` int(11) NOT NULL AUTO_INCREMENT,
    `content` varchar(500) NOT NULL,
    `title` varchar(200) NOT NULL,
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;