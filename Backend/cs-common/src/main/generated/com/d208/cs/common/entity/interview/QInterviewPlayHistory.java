package com.d208.cs.common.entity.interview;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QInterviewPlayHistory is a Querydsl query type for InterviewPlayHistory
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QInterviewPlayHistory extends EntityPathBase<InterviewPlayHistory> {

    private static final long serialVersionUID = -34636153L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QInterviewPlayHistory interviewPlayHistory = new QInterviewPlayHistory("interviewPlayHistory");

    public final com.d208.cs.common.entity.base.QBaseEntity _super = new com.d208.cs.common.entity.base.QBaseEntity(this);

    //inherited
    public final NumberPath<Long> createdAt = _super.createdAt;

    public final NumberPath<Integer> id = createNumber("id", Integer.class);

    public final com.d208.cs.common.entity.member.QMember member;

    //inherited
    public final NumberPath<Long> updatedAt = _super.updatedAt;

    public QInterviewPlayHistory(String variable) {
        this(InterviewPlayHistory.class, forVariable(variable), INITS);
    }

    public QInterviewPlayHistory(Path<? extends InterviewPlayHistory> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QInterviewPlayHistory(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QInterviewPlayHistory(PathMetadata metadata, PathInits inits) {
        this(InterviewPlayHistory.class, metadata, inits);
    }

    public QInterviewPlayHistory(Class<? extends InterviewPlayHistory> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.member = inits.isInitialized("member") ? new com.d208.cs.common.entity.member.QMember(forProperty("member")) : null;
    }

}

