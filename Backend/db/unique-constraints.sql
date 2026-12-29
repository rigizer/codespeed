-- 기존 운영 DB의 member.fcm_token을 NULL 허용으로 바꾸고, 중복 저장을 막는 UNIQUE 제약을 추가하는 안내 (MariaDB, coredb)
--
-- 새 DB는 앱이 테이블을 만들 때 제약도 함께 만들므로 이 파일이 필요 없다.
-- 기존 DB도 DDL_AUTO=update로 기동하면 중복이 없는 테이블에는 앱이 제약을 추가한다. 이미 있는 제약은 5단계가 건너뛴다.
-- fcm_token의 NOT NULL은 DDL_AUTO=update로 풀리지 않으므로 2단계를 직접 실행해야 한다.
-- 기존 DB에 중복된 행이 있으면 제약을 추가할 수 없다. 이때도 앱은 기동하고 중복을 처리하지만, 중복이 계속 생길 수 있다.
--
-- 1. 전체를 한 번에 실행하지 말고, 백업한 뒤 단계별로 결과를 확인하며 실행한다.
-- 2. 앱을 멈춘 상태에서 2~5단계를 실행한다. 실행하는 동안 새 중복이 생기지 않게 하기 위해서다.
-- 백업 예: mariadb-dump --single-transaction coredb member question_like question_bookmark answer_like > backup.sql

-- ========== 1단계: 중복 확인 (조회만 함) ==========
-- 결과가 모두 비어 있으면 2단계를 실행하고 5단계로 넘어간다.
SELECT member_id, question_id, COUNT(*) AS cnt, GROUP_CONCAT(id ORDER BY id) AS ids
FROM question_like GROUP BY member_id, question_id HAVING COUNT(*) > 1;

SELECT member_id, question_id, COUNT(*) AS cnt, GROUP_CONCAT(id ORDER BY id) AS ids
FROM question_bookmark GROUP BY member_id, question_id HAVING COUNT(*) > 1;

SELECT member_id, answer_id, COUNT(*) AS cnt, GROUP_CONCAT(id ORDER BY id) AS ids
FROM answer_like GROUP BY member_id, answer_id HAVING COUNT(*) > 1;

SELECT email, provider, COUNT(*) AS cnt, GROUP_CONCAT(id ORDER BY id) AS ids, GROUP_CONCAT(is_leave ORDER BY id) AS is_leave
FROM member GROUP BY email, provider HAVING COUNT(*) > 1;

-- ========== 2단계: member.fcm_token을 NULL 허용으로 변경 ==========
-- 회원 탈퇴와 4단계는 fcm_token을 NULL로 바꾼다. 예전 DB는 이 컬럼이 NOT NULL이라 실패하므로 중복이 없어도 실행한다.
-- 컬럼의 타입과 문자셋은 그대로 둔다. 이미 NULL을 허용하는 DB에서 실행해도 달라지지 않는다.
SELECT CONCAT('ALTER TABLE member MODIFY fcm_token ', COLUMN_TYPE,
              ' CHARACTER SET ', CHARACTER_SET_NAME, ' COLLATE ', COLLATION_NAME, ' NULL')
INTO @fcm_token_nullable
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member' AND COLUMN_NAME = 'fcm_token';
EXECUTE IMMEDIATE @fcm_token_nullable;

-- IS_NULLABLE이 YES인지 확인한다.
SELECT COLUMN_TYPE, IS_NULLABLE FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member' AND COLUMN_NAME = 'fcm_token';

-- ========== 3단계: 좋아요, 북마크 정리 ==========
-- 가장 먼저 저장된 행만 남긴다. 먼저 삭제할 행을 조회해 1단계 결과와 맞는지 확인한다.
SELECT d.* FROM question_like d
JOIN question_like k ON k.member_id = d.member_id AND k.question_id = d.question_id AND k.id < d.id
GROUP BY d.id;

SELECT d.* FROM question_bookmark d
JOIN question_bookmark k ON k.member_id = d.member_id AND k.question_id = d.question_id AND k.id < d.id
GROUP BY d.id;

SELECT d.* FROM answer_like d
JOIN answer_like k ON k.member_id = d.member_id AND k.answer_id = d.answer_id AND k.id < d.id
GROUP BY d.id;

-- 조회 결과가 맞으면 삭제한다. 삭제된 행 수가 조회한 행 수와 다르면 COMMIT 대신 ROLLBACK을 실행한다.
START TRANSACTION;
DELETE d FROM question_like d
JOIN question_like k ON k.member_id = d.member_id AND k.question_id = d.question_id AND k.id < d.id;
DELETE d FROM question_bookmark d
JOIN question_bookmark k ON k.member_id = d.member_id AND k.question_id = d.question_id AND k.id < d.id;
DELETE d FROM answer_like d
JOIN answer_like k ON k.member_id = d.member_id AND k.answer_id = d.answer_id AND k.id < d.id;
COMMIT;

-- ========== 4단계: 중복 회원 정리 ==========
-- 글과 이력이 연결되어 있어 삭제하지 않는다. 앱이 쓰는 행(가장 작은 id)은 두고, 나머지는 탈퇴 처리하고 이메일을 바꾼다.
-- 먼저 바꿀 회원과 그 회원이 남긴 데이터를 조회한다. 글이나 이력이 있으면 멈추고 어느 행을 남길지 따로 정한다.
SELECT d.id, d.level, d.exp, d.is_leave,
       (SELECT COUNT(*) FROM question q WHERE q.member_id = d.id) AS questions,
       (SELECT COUNT(*) FROM answer a WHERE a.member_id = d.id) AS answers,
       (SELECT COUNT(*) FROM quiz_play_history h WHERE h.member_id = d.id) AS quizzes,
       (SELECT COUNT(*) FROM interview_play_history h WHERE h.member_id = d.id) AS interviews
FROM member d
JOIN member k ON k.email = d.email AND k.provider = d.provider AND k.id < d.id
GROUP BY d.id;

START TRANSACTION;
UPDATE member d
JOIN (SELECT email, provider, MIN(id) AS keep_id FROM member GROUP BY email, provider HAVING COUNT(*) > 1) k
    ON k.email = d.email AND k.provider = d.provider AND d.id > k.keep_id
SET d.email = CONCAT(LEFT(d.email, 38), '#', d.id), d.is_leave = 1, d.fcm_token = NULL;
COMMIT;

-- ========== 5단계: 제약 추가 ==========
-- 1단계의 조회가 모두 비어 있는지 다시 확인한 뒤 실행한다. 이름은 엔티티에 적은 것과 같아야 한다.
ALTER TABLE question_like ADD UNIQUE INDEX IF NOT EXISTS uk_question_like_member (member_id, question_id);
ALTER TABLE question_bookmark ADD UNIQUE INDEX IF NOT EXISTS uk_question_bookmark_member (member_id, question_id);
ALTER TABLE answer_like ADD UNIQUE INDEX IF NOT EXISTS uk_answer_like_member (member_id, answer_id);
ALTER TABLE member ADD UNIQUE INDEX IF NOT EXISTS uk_member_email_provider (email, provider);

-- ========== 되돌리기 ==========
-- 5단계의 제약만 되돌린다. 3~4단계에서 바꾼 행은 백업으로 복구한다.
-- 2단계는 되돌리지 않는다. 현재 앱은 fcm_token에 NULL을 저장하므로 NOT NULL로 되돌리면 회원 탈퇴가 실패한다.
-- ALTER TABLE question_like DROP INDEX IF EXISTS uk_question_like_member;
-- ALTER TABLE question_bookmark DROP INDEX IF EXISTS uk_question_bookmark_member;
-- ALTER TABLE answer_like DROP INDEX IF EXISTS uk_answer_like_member;
-- ALTER TABLE member DROP INDEX IF EXISTS uk_member_email_provider;
