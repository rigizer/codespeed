package com.d208.cs.common.entity.quiz;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QQuizPlayHistory is a Querydsl query type for QuizPlayHistory
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QQuizPlayHistory extends EntityPathBase<QuizPlayHistory> {

    private static final long serialVersionUID = 1747557069L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QQuizPlayHistory quizPlayHistory = new QQuizPlayHistory("quizPlayHistory");

    public final com.d208.cs.common.entity.base.QBaseEntity _super = new com.d208.cs.common.entity.base.QBaseEntity(this);

    //inherited
    public final NumberPath<Long> createdAt = _super.createdAt;

    public final NumberPath<Integer> id = createNumber("id", Integer.class);

    public final com.d208.cs.common.entity.member.QMember member;

    //inherited
    public final NumberPath<Long> updatedAt = _super.updatedAt;

    public QQuizPlayHistory(String variable) {
        this(QuizPlayHistory.class, forVariable(variable), INITS);
    }

    public QQuizPlayHistory(Path<? extends QuizPlayHistory> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QQuizPlayHistory(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QQuizPlayHistory(PathMetadata metadata, PathInits inits) {
        this(QuizPlayHistory.class, metadata, inits);
    }

    public QQuizPlayHistory(Class<? extends QuizPlayHistory> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.member = inits.isInitialized("member") ? new com.d208.cs.common.entity.member.QMember(forProperty("member")) : null;
    }

}

