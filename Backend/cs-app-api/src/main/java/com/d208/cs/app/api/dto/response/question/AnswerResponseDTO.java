package com.d208.cs.app.api.dto.response.question;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnswerResponseDTO {
    private int id;
    private boolean isWriter;
    private String memberNickname;
    private String profileImg;
    private int questionId;
    private String content;
    private boolean isDeleted;
    private int likeCnt;
    private boolean isLike;

    @Builder
    public AnswerResponseDTO(int id, boolean isWriter, String memberNickname, String profileImg, int questionId, String content, boolean isDeleted, int likeCnt, boolean isLike) {
        this.id = id;
        this.isWriter = isWriter;
        this.memberNickname = memberNickname;
        this.profileImg = profileImg;
        this.questionId = questionId;
        this.content = content;
        this.isDeleted = isDeleted;
        this.likeCnt = likeCnt;
        this.isLike = isLike;
    }
}
