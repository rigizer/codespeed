package com.d208.cs.common.repository.interview;

import com.d208.cs.common.entity.interview.InterviewPlayHistory;
import com.d208.cs.common.entity.member.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InterviewPlayHistoryRepository extends JpaRepository<InterviewPlayHistory, Integer> {
    Page<InterviewPlayHistory> findAllByMember(Member member, Pageable pageable);
}
