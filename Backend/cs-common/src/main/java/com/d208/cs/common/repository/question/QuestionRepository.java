package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer> {
    @Override
    @EntityGraph(attributePaths = {"questionLike"})
    Page<Question> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"questionLike"})
    Page<Question> findAllByCategoryIdIn(@Param("categoryId") List<Integer> filter, Pageable pageable);

    @Query(value = """
        SELECT
            q.*
        FROM question AS q
        WHERE q.id = (
            SELECT
                t.id
            FROM (
                SELECT
                    q.id, q.created_at
                FROM question AS q
                LEFT JOIN question_like AS ql
                    ON q.id = ql.question_id
                WHERE q.is_deleted = false
                    AND q.category_id = :categoryId
                GROUP BY q.id
            ) AS t
            ORDER BY t.created_at DESC, t.id DESC
            LIMIT 1
        )
    """
    ,nativeQuery = true)
    Optional<Question> bestQuestionByCategoryId(int categoryId);
}
