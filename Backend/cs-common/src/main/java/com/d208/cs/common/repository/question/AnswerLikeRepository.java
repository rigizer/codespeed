package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.question.Answer;
import com.d208.cs.common.entity.question.AnswerLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnswerLikeRepository extends JpaRepository<AnswerLike, Integer> {
    Optional<AnswerLike> findByAnswerAndMember(Answer answer, Member member);
    long countByAnswer(Answer answer);
}
