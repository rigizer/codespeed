package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer> {
    @Query(value = """
        SELECT
        	SUM(ql.question_id) AS `like`
        	,q.*
        FROM question q
        JOIN question_like ql
        	ON q.id = ql.question_id
        WHERE q.is_deleted = false
        GROUP BY q.id
    """
    ,countQuery = """
        SELECT
        	COUNT(*)
        FROM question q
        JOIN question_like ql
        	ON q.id = ql.question_id
        WHERE q.is_deleted = false
        GROUP BY q.id
    """
    ,nativeQuery = true)
    Page<Question> findAll(Pageable pageable);


    @Query(value = """
        SELECT
        	SUM(ql.question_id) AS `like`
        	,q.*
        FROM question q
        JOIN question_like ql
        	ON q.id = ql.question_id
        WHERE q.is_deleted = false
        	AND q.category_id IN :filter
        GROUP BY q.id
    """
    ,countQuery = """
        SELECT
        	COUNT(*)
        FROM question q
        JOIN question_like ql
        	ON q.id = ql.question_id
        WHERE q.is_deleted = false
        	AND q.category_id IN :filter
        GROUP BY q.id
    """
    ,nativeQuery = true)
    Page<Question> findAllInFilter(List<Integer> filter, Pageable pageable);

    @Query(value = """
        SELECT
            q.*
        FROM question AS q
        WHERE q.id IN (
            SELECT
                t.id
            FROM (
                SELECT *
                FROM (
                    SELECT v.id, v.category_id, v.created_at, IFNULL(MAX(v.like_id), 0) AS `like`
                    FROM (
                        SELECT
                            q.id, q.category_id, q.created_at, ql.id AS like_id
                        FROM question AS q
                        LEFT OUTER JOIN question_like AS ql
                            ON q.id = ql.question_id
                        WHERE q.is_deleted = false
                        ORDER BY q.created_at DESC, q.id DESC
                        LIMIT 18446744073709551615
                    ) AS v
                    GROUP BY v.id
                    ORDER BY v.created_at DESC, v.id DESC
                    LIMIT 18446744073709551615
                ) AS u
                GROUP BY u.category_id
            ) AS t
            ORDER BY q.category_id
        )
    """
    ,nativeQuery = true)
    Optional<List<Question>> bestQuestionByCategory();
}
