package com.d208.cs.common.repository.term;

import com.d208.cs.common.config.QuerydslConfiguration;
import com.d208.cs.common.entity.term.Term;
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
public class TermRepositoryTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    TermRepository termRepository;

    @Test
    public void test() {
        Term term = new Term();
        term.setTitle("개인정보 처리방침");
        term.setContent("(주)코드스피드는 정보주체의 개인정보를 수집·이용 목적으로 명시한 범위 내에서 처리하며, 다음의 경우를 제외하고는 정보주체의 사전 동의 없이는 본래의 목적 범위를 초과하여 처리하거나 제3자에게 제공하지 않습니다.");

        termRepository.save(term);
    }
}
