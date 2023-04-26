package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.QuestionLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionLikeRepository extends JpaRepository<QuestionLike, Integer> {

}
