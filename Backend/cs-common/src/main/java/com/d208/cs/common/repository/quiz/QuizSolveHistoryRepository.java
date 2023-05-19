package com.d208.cs.common.repository.quiz;

import com.d208.cs.common.entity.quiz.QuizSolveHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuizSolveHistoryRepository extends JpaRepository<QuizSolveHistory, Integer> {

}
