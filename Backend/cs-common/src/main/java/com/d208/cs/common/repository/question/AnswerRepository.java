package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.Answer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Integer> {
    @Query(
        value = """
            SELECT
                *
            FROM answer AS a
            WHERE a.question_id = :questionId
                AND a.is_deleted = false
        """
        ,countQuery = """
            SELECT
                COUNT(*)
            FROM answer AS a
            WHERE a.question_id = :questionId
                AND a.is_deleted = false
        """
        ,nativeQuery = true
    )
    Page<Answer> findAll(int questionId, Pageable pageable);

    @Query(
        value = """
            SELECT
                a.*
            FROM answer AS a
            WHERE a.id = (
                SELECT
                    t.answer_id
                FROM (
                    SELECT
                        al.answer_id, a.created_at
                    FROM answer AS a
                    JOIN answer_like AS al
                        ON a.id = al.answer_id
                    JOIN question AS q
                        ON a.question_id = q.id
                    WHERE q.is_deleted = false
                        AND a.is_deleted = false
                        AND q.id = :questionId
                    GROUP BY al.answer_id
                    HAVING MAX(al.id)
                ) AS t
                ORDER BY t.created_at DESC, t.answer_id DESC
                LIMIT 1
            )
        """
        ,nativeQuery = true
    )
    Answer bestAnswer(int questionId);
}
