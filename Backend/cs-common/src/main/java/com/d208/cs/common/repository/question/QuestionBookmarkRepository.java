package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.question.Question;
import com.d208.cs.common.entity.question.QuestionBookmark;
import com.d208.cs.common.entity.question.QuestionLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Repository
public interface QuestionBookmarkRepository extends JpaRepository<QuestionBookmark, Integer> {
    // 동시에 요청해 같은 행이 여러 개 저장된 경우도 처리한다
    List<QuestionBookmark> findAllByQuestionAndMember(Question question, Member member);

    @Query("SELECT l.question.id FROM QuestionBookmark l WHERE l.question IN :questions AND l.member = :member")
    Set<Integer> findQuestionIdsByMember(Collection<Question> questions, Member member);

    @Query("SELECT new com.d208.cs.common.repository.question.IdCount(l.question.id, COUNT(DISTINCT l.member.id)) FROM QuestionBookmark l WHERE l.question IN :questions GROUP BY l.question.id")
    List<IdCount> countByQuestions(Collection<Question> questions);
}
