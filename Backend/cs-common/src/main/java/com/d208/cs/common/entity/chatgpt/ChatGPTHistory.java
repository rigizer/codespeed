package com.d208.cs.common.entity.chatgpt;

import com.d208.cs.common.entity.base.BaseEntity;
import com.d208.cs.common.entity.member.Member;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "CHAT_GPT_HISTORY")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class ChatGPTHistory extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

//    @NotNull
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "MEMBER_ID")
//    private Member member;

    @NotNull
    private String content;

    @NotNull
    String message;

    @NotNull
    int promptTokens;

    @NotNull
    int completionTokens;

    @NotNull
    int totalTokens;
}
