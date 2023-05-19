package com.d208.cs.common.entity.quiz;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QQuizSolveHistory is a Querydsl query type for QuizSolveHistory
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QQuizSolveHistory extends EntityPathBase<QuizSolveHistory> {

    private static final long serialVersionUID = 383743208L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QQuizSolveHistory quizSolveHistory = new QQuizSolveHistory("quizSolveHistory");

    public final NumberPath<Integer> id = createNumber("id", Integer.class);

    public final BooleanPath isCorrect = createBoolean("isCorrect");

    public final QQuiz quiz;

    public final QQuizPlayHistory quizPlayHistory;

    public QQuizSolveHistory(String variable) {
        this(QuizSolveHistory.class, forVariable(variable), INITS);
    }

    public QQuizSolveHistory(Path<? extends QuizSolveHistory> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QQuizSolveHistory(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QQuizSolveHistory(PathMetadata metadata, PathInits inits) {
        this(QuizSolveHistory.class, metadata, inits);
    }

    public QQuizSolveHistory(Class<? extends QuizSolveHistory> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.quiz = inits.isInitialized("quiz") ? new QQuiz(forProperty("quiz")) : null;
        this.quizPlayHistory = inits.isInitialized("quizPlayHistory") ? new QQuizPlayHistory(forProperty("quizPlayHistory"), inits.get("quizPlayHistory")) : null;
    }

}

