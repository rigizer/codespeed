package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.Answer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnswerQRepository {
    Page<Answer> findAllByQuestion_Id(int questionId, Pageable pageable);
    Optional<Answer> bestAnswer(int questionId);
}
