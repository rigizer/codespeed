package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer>, QuestionQRepository {
    // 목록의 좋아요순(QuestionQRepositoryImpl.likeCount)과 같은 기준. 좋아요 수가 같으면 최신 글을 고른다.
    @Query(value = """
        SELECT
            q.*
        FROM question AS q
        WHERE q.is_deleted = false
            AND q.category_id = :categoryId
        ORDER BY (
            SELECT
                COUNT(DISTINCT ql.member_id)
            FROM question_like AS ql
            WHERE ql.question_id = q.id
        ) DESC, q.id DESC
        LIMIT 1
    """
    ,nativeQuery = true)
    Optional<Question> bestQuestionByCategoryId(int categoryId);
}
