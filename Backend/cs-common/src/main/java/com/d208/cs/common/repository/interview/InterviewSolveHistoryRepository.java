package com.d208.cs.common.repository.interview;

import com.d208.cs.common.entity.interview.InterviewSolveHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewSolveHistoryRepository extends JpaRepository<InterviewSolveHistory, Integer> {
    List<InterviewSolveHistory> findAllByInterviewPlayHistory_Id(int interviewiPlayId);
}
