package com.d208.cs.common.amazon;

import com.d208.cs.common.config.QuerydslConfiguration;
import com.d208.cs.common.repository.amazon.AWSS3HistoryRepository;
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
public class AWSS3HistoryRepositoryTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    AWSS3HistoryRepository awss3HistoryRepository;

    @Test
    public void test() {

    }
}
