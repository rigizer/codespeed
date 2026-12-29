package com.d208.cs.common.repository.naver;

import com.d208.cs.common.entity.naver.NaverClovaHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NaverClovaHistoryRepository extends JpaRepository<NaverClovaHistory, Integer> {
    Optional<NaverClovaHistory> findFirstByContentOrderById(String content);
}
