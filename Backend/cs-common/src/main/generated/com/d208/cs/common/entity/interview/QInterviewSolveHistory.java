package com.d208.cs.common.entity.interview;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QInterviewSolveHistory is a Querydsl query type for InterviewSolveHistory
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QInterviewSolveHistory extends EntityPathBase<InterviewSolveHistory> {

    private static final long serialVersionUID = 970328174L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QInterviewSolveHistory interviewSolveHistory = new QInterviewSolveHistory("interviewSolveHistory");

    public final NumberPath<Integer> facialScore = createNumber("facialScore", Integer.class);

    public final NumberPath<Integer> id = createNumber("id", Integer.class);

    public final QInterview interview;

    public final QInterviewPlayHistory interviewPlayHistory;

    public final BooleanPath isCorrect = createBoolean("isCorrect");

    public final StringPath memberAnswer = createString("memberAnswer");

    public QInterviewSolveHistory(String variable) {
        this(InterviewSolveHistory.class, forVariable(variable), INITS);
    }

    public QInterviewSolveHistory(Path<? extends InterviewSolveHistory> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QInterviewSolveHistory(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QInterviewSolveHistory(PathMetadata metadata, PathInits inits) {
        this(InterviewSolveHistory.class, metadata, inits);
    }

    public QInterviewSolveHistory(Class<? extends InterviewSolveHistory> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.interview = inits.isInitialized("interview") ? new QInterview(forProperty("interview"), inits.get("interview")) : null;
        this.interviewPlayHistory = inits.isInitialized("interviewPlayHistory") ? new QInterviewPlayHistory(forProperty("interviewPlayHistory"), inits.get("interviewPlayHistory")) : null;
    }

}

