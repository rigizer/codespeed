package com.d208.cs.app.api.dto.response.question;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnswerResponseDTO {
    private int id;
    private int memberId;
    private String memberNickname;
    private int questionId;
    private String content;
    private boolean isDeleted;
    private int likeCnt;
    private boolean isLike;

    @Builder
    public AnswerResponseDTO(int id, int memberId, String memberNickname, int questionId, String content, boolean isDeleted, int likeCnt, boolean isLike) {
        this.id = id;
        this.memberId = memberId;
        this.memberNickname = memberNickname;
        this.questionId = questionId;
        this.content = content;
        this.isDeleted = isDeleted;
        this.likeCnt = likeCnt;
        this.isLike = isLike;
    }
}
