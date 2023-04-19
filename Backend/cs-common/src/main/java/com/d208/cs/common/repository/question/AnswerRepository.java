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
                AND a.is_deleted = :isDeleted
        """
        ,countQuery = """
            SELECT
                COUNT(*)
            FROM answer AS a
            WHERE a.question_id = 1
                AND a.is_deleted = false
        """
        ,nativeQuery = true
    )
    Page<Answer> findAll(int questionId, boolean isDeleted, Pageable pageable);
}
