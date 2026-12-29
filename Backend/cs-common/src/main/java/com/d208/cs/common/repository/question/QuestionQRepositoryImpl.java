package com.d208.cs.common.repository.question;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.question.Question;
import com.querydsl.core.QueryResults;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.JPAExpressions;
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
import static com.d208.cs.common.entity.question.QQuestionBookmark.questionBookmark;
import static com.d208.cs.common.entity.question.QQuestionLike.questionLike;

@Repository
@RequiredArgsConstructor
public class QuestionQRepositoryImpl implements QuestionQRepository {
    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Question> findAllByAllCategory(Pageable pageable) {
        return findAll(null, pageable);
    }

    @Override
    public Page<Question> findAllByCategoryIdIn(List<Integer> filter, Pageable pageable) {
        return findAll(question.category.id.in(filter), pageable);
    }

    @Override
    public Page<Question> findAllByBookmark(Member member, Pageable pageable) {
        return findAll(
                JPAExpressions.selectOne()
                        .from(questionBookmark)
                        .where(questionBookmark.question.id.eq(question.id), questionBookmark.member.eq(member))
                        .exists(),
                pageable
        );
    }

    private Page<Question> findAll(Predicate condition, Pageable pageable) {
        QueryResults<Question> result = queryFactory
                .selectFrom(question)
                .where(condition)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(setOrderBy(pageable))
                .fetchResults();

        return new PageImpl<>(result.getResults(), pageable, result.getTotal());
    }

    /** 좋아요와 답변을 함께 조인하면 두 개수가 곱해지므로 따로 센다. 개수가 같으면 ID로 순서를 고정해 페이지 사이에 글이 겹치거나 빠지지 않게 한다. */
    private OrderSpecifier<?>[] setOrderBy(Pageable pageable) {
        Sort.Order order = pageable.getSort().stream().findFirst().orElse(Sort.Order.desc(BoardUtils.SORT_BY_ID));
        Order direction = order.getDirection().isAscending() ? Order.ASC : Order.DESC;
        OrderSpecifier<Integer> byId = new OrderSpecifier<>(direction, question.id);

        return switch (order.getProperty()) {
            case BoardUtils.SORT_BY_LIKE -> new OrderSpecifier<?>[]{new OrderSpecifier<>(direction, likeCount()), byId};
            case BoardUtils.SORT_BY_BEST -> new OrderSpecifier<?>[]{new OrderSpecifier<>(direction, answerCount()), byId};
            default -> new OrderSpecifier<?>[]{byId};
        };
    }

    // 목록에 표시하는 개수(QuestionLikeRepository.countByQuestions)와 같은 기준
    private static Expression<Long> likeCount() {
        return JPAExpressions.select(questionLike.member.id.countDistinct())
                .from(questionLike)
                .where(questionLike.question.id.eq(question.id));
    }

    // 목록에 표시하는 개수(AnswerRepository.countByQuestions)와 같은 기준. 삭제된 답변은 엔티티의 @SQLRestriction으로 제외된다.
    private static Expression<Long> answerCount() {
        return JPAExpressions.select(answer.id.count())
                .from(answer)
                .where(answer.question.id.eq(question.id));
    }
}
