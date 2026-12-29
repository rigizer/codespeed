package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.question.Answer;
import com.d208.cs.common.entity.question.AnswerLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Repository
public interface AnswerLikeRepository extends JpaRepository<AnswerLike, Integer> {
    // 동시에 요청해 같은 행이 여러 개 저장된 경우도 처리한다
    List<AnswerLike> findAllByAnswerAndMember(Answer answer, Member member);

    @Query("SELECT l.answer.id FROM AnswerLike l WHERE l.answer IN :answers AND l.member = :member")
    Set<Integer> findAnswerIdsByMember(Collection<Answer> answers, Member member);

    @Query("SELECT new com.d208.cs.common.repository.question.IdCount(l.answer.id, COUNT(DISTINCT l.member.id)) FROM AnswerLike l WHERE l.answer IN :answers GROUP BY l.answer.id")
    List<IdCount> countByAnswers(Collection<Answer> answers);
}
