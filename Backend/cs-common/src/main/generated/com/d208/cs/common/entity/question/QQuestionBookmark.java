package com.d208.cs.common.entity.question;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QQuestionBookmark is a Querydsl query type for QuestionBookmark
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QQuestionBookmark extends EntityPathBase<QuestionBookmark> {

    private static final long serialVersionUID = -322271767L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QQuestionBookmark questionBookmark = new QQuestionBookmark("questionBookmark");

    public final com.d208.cs.common.entity.base.QBaseEntity _super = new com.d208.cs.common.entity.base.QBaseEntity(this);

    //inherited
    public final NumberPath<Long> createdAt = _super.createdAt;

    public final NumberPath<Integer> id = createNumber("id", Integer.class);

    public final com.d208.cs.common.entity.member.QMember member;

    public final QQuestion question;

    //inherited
    public final NumberPath<Long> updatedAt = _super.updatedAt;

    public QQuestionBookmark(String variable) {
        this(QuestionBookmark.class, forVariable(variable), INITS);
    }

    public QQuestionBookmark(Path<? extends QuestionBookmark> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QQuestionBookmark(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QQuestionBookmark(PathMetadata metadata, PathInits inits) {
        this(QuestionBookmark.class, metadata, inits);
    }

    public QQuestionBookmark(Class<? extends QuestionBookmark> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.member = inits.isInitialized("member") ? new com.d208.cs.common.entity.member.QMember(forProperty("member")) : null;
        this.question = inits.isInitialized("question") ? new QQuestion(forProperty("question"), inits.get("question")) : null;
    }

}

