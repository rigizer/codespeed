package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.question.Question;
import com.d208.cs.common.entity.question.QuestionLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuestionLikeRepository extends JpaRepository<QuestionLike, Integer> {
    Optional<QuestionLike> findByQuestionAndMember(Question question, Member member);

    long countByQuestion(Question question);
}
