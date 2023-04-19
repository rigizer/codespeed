package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer> {
    @Query(value = """
        SELECT
        	SUM(ql.question_id) AS `like`
        	,q.*
        FROM question q
        JOIN question_like ql
        	ON q.id = ql.question_id
        WHERE q.is_deleted = :isDeleted
        GROUP BY q.id
    """
    ,countQuery = """
        SELECT
        	COUNT(*)
        FROM question q
        JOIN question_like ql
        	ON q.id = ql.question_id
        WHERE q.is_deleted = :isDeleted
        GROUP BY q.id
    """
    ,nativeQuery = true)
    Page<Question> findAllByQuestion(boolean isDeleted, Pageable pageable);


    @Query(value = """
        SELECT
        	SUM(ql.question_id) AS `like`
        	,q.*
        FROM question q
        JOIN question_like ql
        	ON q.id = ql.question_id
        WHERE q.is_deleted = :isDeleted
        	AND q.category_id IN :filter
        GROUP BY q.id
    """
    ,countQuery = """
        SELECT
        	COUNT(*)
        FROM question q
        JOIN question_like ql
        	ON q.id = ql.question_id
        WHERE q.is_deleted = :isDeleted
        	AND q.category_id IN :filter
        GROUP BY q.id
    """
    ,nativeQuery = true)
    Page<Question> findAllByQuestionInFilter(boolean isDeleted, List<Integer> filter, Pageable pageable);
}
