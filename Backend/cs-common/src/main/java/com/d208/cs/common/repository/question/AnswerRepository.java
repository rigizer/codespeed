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
public interface AnswerRepository extends JpaRepository<Answer, Integer>, AnswerQRepository {
    int countByQuestion(Question question);
}
