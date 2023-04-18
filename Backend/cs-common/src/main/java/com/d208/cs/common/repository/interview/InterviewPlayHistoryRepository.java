package com.d208.cs.common.repository.interview;

import com.d208.cs.common.entity.interview.InterviewPlayHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InterviewPlayHistoryRepository extends JpaRepository<InterviewPlayHistory, Integer> {

}
