package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.question.Answer;
import com.d208.cs.common.util.board.BoardUtils;
import com.querydsl.core.QueryResults;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.d208.cs.common.entity.question.QAnswer.answer;
import static com.d208.cs.common.entity.question.QAnswerLike.answerLike;

@Repository
@RequiredArgsConstructor
public class AnswerQRepositoryImpl implements AnswerQRepository {
    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Answer> findAllByQuestion_Id(int questionId, Pageable pageable) {
        QueryResults<Answer> result = queryFactory
                .selectFrom(answer)
                .leftJoin(answerLike)
                .on(answer.id.eq(answerLike.answer.id))
                .where(answer.question.id.eq(questionId))
                .groupBy(answer.id)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(setOrderBy(pageable))
                .fetchResults();

        return new PageImpl<>(result.getResults(), pageable, result.getTotal());
    }

    private OrderSpecifier<?>[] setOrderBy(Pageable pageable) {
        if (!pageable.getSort().isEmpty()) {
            for (Sort.Order order: pageable.getSort()) {
                Order direction = order.getDirection().isAscending() ? Order.ASC : Order.DESC;

                switch(order.getProperty()) {
                    case BoardUtils.SORT_BY_LIKE -> {
                        return new OrderSpecifier<?>[] {
                            new OrderSpecifier(direction, answerLike.id.count())
                            ,new OrderSpecifier(direction, answer.id)
                        };
                    }
                    default -> {
                        return new OrderSpecifier<?>[] {
                            new OrderSpecifier(direction, answer.id)
                        };
                    }
                }
            }
        }

        return null;
    }

    public Optional<Answer> bestAnswer(int questionId) {
        Answer result = queryFactory
                .selectFrom(answer)
                .leftJoin(answerLike)
                .on(answer.id.eq(answerLike.answer.id))
                .where(answer.question.id.eq(questionId))
                .groupBy(answer.id)
                .limit(1)
                .orderBy(
                    answerLike.id.count().desc()
                    ,answer.id.desc()
                ).fetchOne();

        return Optional.ofNullable(result);
    }
}
