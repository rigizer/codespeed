package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.question.Question;
import com.querydsl.core.QueryResults;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.d208.cs.common.util.board.BoardUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.d208.cs.common.entity.question.QAnswer.answer;
import static com.d208.cs.common.entity.question.QQuestion.question;
import static com.d208.cs.common.entity.category.QCategory.category;
import static com.d208.cs.common.entity.question.QQuestionBookmark.questionBookmark;
import static com.d208.cs.common.entity.question.QQuestionLike.questionLike;

@Repository
@RequiredArgsConstructor
public class QuestionQRepositoryImpl implements QuestionQRepository {
    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Question> findAllByAllCategory(Pageable pageable) {
        QueryResults<Question> result = queryFactory
                .selectFrom(question)
                .leftJoin(questionLike)
                .on(question.id.eq(questionLike.question.id))
                .leftJoin(answer)
                .on(question.id.eq(answer.question.id))
                .groupBy(question.id)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(setOrderBy(pageable))
                .fetchResults();

        return new PageImpl<>(result.getResults(), pageable, result.getTotal());
    }

    @Override
    public Page<Question> findAllByCategoryIdIn(List<Integer> filter, Pageable pageable) {
        QueryResults<Question> result = queryFactory
                .selectFrom(question)
                .leftJoin(questionLike)
                .on(question.id.eq(questionLike.question.id))
                .leftJoin(answer)
                .on(question.id.eq(answer.question.id))
                .where(category.id.in(filter))
                .groupBy(question.id)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(setOrderBy(pageable))
                .fetchResults();

        return new PageImpl<>(result.getResults(), pageable, result.getTotal());
    }

    @Override
    public Page<Question> findAllByBookmark(Member member, Pageable pageable) {
        QueryResults<Question> result = queryFactory
                .selectFrom(question)
                .leftJoin(questionLike)
                .on(question.id.eq(questionLike.question.id))
                .leftJoin(answer)
                .on(question.id.eq(answer.question.id))
                .leftJoin(questionBookmark)
                .on(question.id.eq(questionBookmark.question.id))
                .where(questionBookmark.member.eq(member))
                .groupBy(question.id)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(setOrderBy(pageable))
                .fetchResults();

        return new PageImpl<>(result.getResults(), pageable, result.getTotal());
    }

    private OrderSpecifier<?> setOrderBy(Pageable pageable) {
        if (!pageable.getSort().isEmpty()) {
            for (Sort.Order order: pageable.getSort()) {
                Order direction = order.getDirection().isAscending() ? Order.ASC : Order.DESC;

                switch(order.getProperty()) {
                    case BoardUtils.SORT_BY_LIKE -> {
                        return new OrderSpecifier(direction, questionLike.id.count());
                    }
                    case BoardUtils.SORT_BY_BEST -> {
                        return new OrderSpecifier(direction, answer.id.count());
                    }
                    default -> {
                        return new OrderSpecifier(direction, question.id);
                    }
                }
            }
        }

        return null;
    }
}
