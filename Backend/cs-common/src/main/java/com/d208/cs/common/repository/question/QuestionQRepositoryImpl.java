package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.Question;
import com.querydsl.core.QueryResults;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.d208.cs.common.entity.question.QQuestion.question;
import static com.d208.cs.common.entity.category.QCategory.category;

@Repository
@RequiredArgsConstructor
public class QuestionQRepositoryImpl implements QuestionQRepository {
    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Question> findAll(Pageable pageable) {
        QueryResults<Question> result = queryFactory
                .selectFrom(question)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetchResults();

        return new PageImpl<>(result.getResults(), pageable, result.getTotal());
    }

    @Override
    public Page<Question> findAllByCategoryIdIn(List<Integer> filter, Pageable pageable) {
        QueryResults<Question> result = queryFactory
                .selectFrom(question)
                .where(category.id.in(filter))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetchResults();

        return new PageImpl<>(result.getResults(), pageable, result.getTotal());
    }
}
