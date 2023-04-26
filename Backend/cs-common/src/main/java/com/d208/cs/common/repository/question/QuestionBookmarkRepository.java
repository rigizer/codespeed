package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.QuestionBookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionBookmarkRepository extends JpaRepository<QuestionBookmark, Integer> {

}
