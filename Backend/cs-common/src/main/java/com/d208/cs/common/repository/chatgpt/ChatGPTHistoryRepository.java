package com.d208.cs.common.repository.chatgpt;

import com.d208.cs.common.entity.chatgpt.ChatGPTHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatGPTHistoryRepository extends JpaRepository<ChatGPTHistory, Integer> {
    Optional<ChatGPTHistory> findFirstByContentOrderById(String content);
}
