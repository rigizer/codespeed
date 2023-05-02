package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.Answer;
import com.d208.cs.common.entity.question.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Integer> {
    @EntityGraph(attributePaths = {"answerLike"})
    Page<Answer> findAllByQuestionId(int questionId, Pageable pageable);

    @Query(
        value = """
            SELECT
                a.*
            FROM answer AS a
            WHERE a.id = (
                SELECT
                    t.id
                FROM (
                    SELECT
                        a.id, a.created_at
                    FROM answer AS a
                    LEFT JOIN answer_like AS al
                        ON a.id = al.answer_id
                    WHERE a.is_deleted = false
                        AND a.question_id = :questionId
                    GROUP BY a.id
                ) AS t
                ORDER BY t.created_at DESC, t.id DESC
                LIMIT 1
            )
        """
        ,nativeQuery = true
    )
    Optional<Answer> bestAnswer(int questionId);

    int countByQuestion(Question question);
}
