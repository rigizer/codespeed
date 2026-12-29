package com.d208.cs.common.repository.category;

import com.d208.cs.common.config.QuerydslConfiguration;
import com.d208.cs.common.entity.category.Category;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Import(QuerydslConfiguration.class)
@EnableJpaRepositories(basePackages = "com.d208.cs.common.repository")
public class CategoryRepositoryTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    public void test() {
        Category category1 = new Category();
        category1.setName("카테고리 1");
        category1 = categoryRepository.save(category1);

        Category category2 = new Category();
        category2.setName("카테고리 2");
        category2 = categoryRepository.save(category2);

        Category cate1 = categoryRepository.findById(category1.getId()).orElseThrow(() -> {
            throw new NullPointerException("Category 1을(를) 찾을 수 없습니다");
        });
        logger.debug("cate1: {}", cate1);
        assertEquals(cate1.getName(), "카테고리 1");

        Category cate2 = categoryRepository.findById(category2.getId()).orElseThrow(() -> {
            throw new NullPointerException("Category 2을(를) 찾을 수 없습니다");
        });
        logger.debug("cate2: {}", cate2);
        assertEquals(cate2.getName(), "카테고리 2");
    }
}
