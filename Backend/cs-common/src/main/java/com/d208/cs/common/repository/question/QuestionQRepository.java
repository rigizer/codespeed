package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.question.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionQRepository {
    Page<Question> findAllByAllCategory(Pageable pageable);
    Page<Question> findAllByCategoryIdIn(List<Integer> filter, Pageable pageable);
    Page<Question> findAllByBookmark(Member member, Pageable pageable);
}
