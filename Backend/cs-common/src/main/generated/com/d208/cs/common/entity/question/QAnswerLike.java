package com.d208.cs.common.entity.question;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QAnswerLike is a Querydsl query type for AnswerLike
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAnswerLike extends EntityPathBase<AnswerLike> {

    private static final long serialVersionUID = 1822662882L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QAnswerLike answerLike = new QAnswerLike("answerLike");

    public final com.d208.cs.common.entity.base.QBaseEntity _super = new com.d208.cs.common.entity.base.QBaseEntity(this);

    public final QAnswer answer;

    //inherited
    public final NumberPath<Long> createdAt = _super.createdAt;

    public final NumberPath<Integer> id = createNumber("id", Integer.class);

    public final com.d208.cs.common.entity.member.QMember member;

    //inherited
    public final NumberPath<Long> updatedAt = _super.updatedAt;

    public QAnswerLike(String variable) {
        this(AnswerLike.class, forVariable(variable), INITS);
    }

    public QAnswerLike(Path<? extends AnswerLike> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QAnswerLike(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QAnswerLike(PathMetadata metadata, PathInits inits) {
        this(AnswerLike.class, metadata, inits);
    }

    public QAnswerLike(Class<? extends AnswerLike> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.answer = inits.isInitialized("answer") ? new QAnswer(forProperty("answer"), inits.get("answer")) : null;
        this.member = inits.isInitialized("member") ? new com.d208.cs.common.entity.member.QMember(forProperty("member")) : null;
    }

}

