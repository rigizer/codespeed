package com.d208.cs.common.entity.naver;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QNaverClovaHistory is a Querydsl query type for NaverClovaHistory
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QNaverClovaHistory extends EntityPathBase<NaverClovaHistory> {

    private static final long serialVersionUID = -1100567686L;

    public static final QNaverClovaHistory naverClovaHistory = new QNaverClovaHistory("naverClovaHistory");

    public final com.d208.cs.common.entity.base.QBaseEntity _super = new com.d208.cs.common.entity.base.QBaseEntity(this);

    public final StringPath content = createString("content");

    //inherited
    public final NumberPath<Long> createdAt = _super.createdAt;

    public final NumberPath<Integer> id = createNumber("id", Integer.class);

    public final StringPath name = createString("name");

    //inherited
    public final NumberPath<Long> updatedAt = _super.updatedAt;

    public QNaverClovaHistory(String variable) {
        super(NaverClovaHistory.class, forVariable(variable));
    }

    public QNaverClovaHistory(Path<? extends NaverClovaHistory> path) {
        super(path.getType(), path.getMetadata());
    }

    public QNaverClovaHistory(PathMetadata metadata) {
        super(NaverClovaHistory.class, metadata);
    }

}

