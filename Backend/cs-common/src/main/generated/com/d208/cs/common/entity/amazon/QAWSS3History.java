package com.d208.cs.common.entity.amazon;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QAWSS3History is a Querydsl query type for AWSS3History
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QAWSS3History extends EntityPathBase<AWSS3History> {

    private static final long serialVersionUID = -817383194L;

    public static final QAWSS3History aWSS3History = new QAWSS3History("aWSS3History");

    public final com.d208.cs.common.entity.base.QBaseEntity _super = new com.d208.cs.common.entity.base.QBaseEntity(this);

    public final StringPath contentType = createString("contentType");

    //inherited
    public final NumberPath<Long> createdAt = _super.createdAt;

    public final StringPath extension = createString("extension");

    public final StringPath fileUrl = createString("fileUrl");

    public final NumberPath<Integer> id = createNumber("id", Integer.class);

    public final StringPath name = createString("name");

    public final NumberPath<Long> size = createNumber("size", Long.class);

    //inherited
    public final NumberPath<Long> updatedAt = _super.updatedAt;

    public QAWSS3History(String variable) {
        super(AWSS3History.class, forVariable(variable));
    }

    public QAWSS3History(Path<? extends AWSS3History> path) {
        super(path.getType(), path.getMetadata());
    }

    public QAWSS3History(PathMetadata metadata) {
        super(AWSS3History.class, metadata);
    }

}

