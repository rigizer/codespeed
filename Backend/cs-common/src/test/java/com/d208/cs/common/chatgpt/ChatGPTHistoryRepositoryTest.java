package com.d208.cs.common.chatgpt;

import com.d208.cs.common.repository.chatgpt.ChatGPTHistoryRepository;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@DataJpaTest
@EnableJpaRepositories(basePackages = "com.d208.cs.common.repository")
public class ChatGPTHistoryRepositoryTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    ChatGPTHistoryRepository chatGPTHistoryRepository;

    @Test
    public void test() {

    }
}
