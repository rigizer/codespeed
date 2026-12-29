package com.d208.cs.common.naver;

import com.d208.cs.common.config.QuerydslConfiguration;
import com.d208.cs.common.repository.naver.NaverClovaHistoryRepository;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@DataJpaTest
@Import(QuerydslConfiguration.class)
@EnableJpaRepositories(basePackages = "com.d208.cs.common.repository")
public class NaverClovaHistoryRepositoryTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    NaverClovaHistoryRepository naverClovaHistoryRepository;

    @Test
    public void test() {

    }
}
