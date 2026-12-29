package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.Answer;
import com.d208.cs.common.entity.question.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Integer>, AnswerQRepository {
    @Query("SELECT new com.d208.cs.common.repository.question.IdCount(a.question.id, COUNT(a)) FROM Answer a WHERE a.question IN :questions GROUP BY a.question.id")
    List<IdCount> countByQuestions(Collection<Question> questions);
}
