package com.d208.cs.common.repository.quiz;

import com.d208.cs.common.entity.quiz.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Integer> {
    @Query(value = "SELECT * FROM quiz ORDER BY RAND() LIMIT 10", nativeQuery = true)
    List<Quiz> findRandomQuiz();
}
