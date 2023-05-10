package com.d208.cs.common.entity.chatgpt;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;


/**
 * QChatGPTHistory is a Querydsl query type for ChatGPTHistory
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QChatGPTHistory extends EntityPathBase<ChatGPTHistory> {

    private static final long serialVersionUID = -418749289L;

    public static final QChatGPTHistory chatGPTHistory = new QChatGPTHistory("chatGPTHistory");

    public final com.d208.cs.common.entity.base.QBaseEntity _super = new com.d208.cs.common.entity.base.QBaseEntity(this);

    public final NumberPath<Integer> completionTokens = createNumber("completionTokens", Integer.class);

    public final StringPath content = createString("content");

    //inherited
    public final NumberPath<Long> createdAt = _super.createdAt;

    public final NumberPath<Integer> id = createNumber("id", Integer.class);

    public final StringPath message = createString("message");

    public final NumberPath<Integer> promptTokens = createNumber("promptTokens", Integer.class);

    public final NumberPath<Integer> totalTokens = createNumber("totalTokens", Integer.class);

    //inherited
    public final NumberPath<Long> updatedAt = _super.updatedAt;

    public QChatGPTHistory(String variable) {
        super(ChatGPTHistory.class, forVariable(variable));
    }

    public QChatGPTHistory(Path<? extends ChatGPTHistory> path) {
        super(path.getType(), path.getMetadata());
    }

    public QChatGPTHistory(PathMetadata metadata) {
        super(ChatGPTHistory.class, metadata);
    }

}

