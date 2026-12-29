package com.d208.cs.common;

import com.d208.cs.common.config.QuerydslConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@Import(QuerydslConfiguration.class)
@ActiveProfiles("test")
class CsCommonApplicationTests {

    @Test
    void contextLoads() {
    }

}
