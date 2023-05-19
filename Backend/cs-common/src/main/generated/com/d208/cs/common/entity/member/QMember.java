package com.d208.cs.common.entity.member;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QMember is a Querydsl query type for Member
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMember extends EntityPathBase<Member> {

    private static final long serialVersionUID = -858078829L;

    public static final QMember member = new QMember("member1");

    public final com.d208.cs.common.entity.base.QBaseEntity _super = new com.d208.cs.common.entity.base.QBaseEntity(this);

    //inherited
    public final NumberPath<Long> createdAt = _super.createdAt;

    public final StringPath email = createString("email");

    public final NumberPath<Integer> exp = createNumber("exp", Integer.class);

    public final StringPath fcmToken = createString("fcmToken");

    public final NumberPath<Integer> id = createNumber("id", Integer.class);

    public final BooleanPath isLeave = createBoolean("isLeave");

    public final NumberPath<Integer> level = createNumber("level", Integer.class);

    public final StringPath nickname = createString("nickname");

    public final StringPath profileImg = createString("profileImg");

    public final EnumPath<com.d208.cs.common.type.Provider> provider = createEnum("provider", com.d208.cs.common.type.Provider.class);

    public final EnumPath<com.d208.cs.common.type.Role> role = createEnum("role", com.d208.cs.common.type.Role.class);

    //inherited
    public final NumberPath<Long> updatedAt = _super.updatedAt;

    public QMember(String variable) {
        super(Member.class, forVariable(variable));
    }

    public QMember(Path<? extends Member> path) {
        super(path.getType(), path.getMetadata());
    }

    public QMember(PathMetadata metadata) {
        super(Member.class, metadata);
    }

}

