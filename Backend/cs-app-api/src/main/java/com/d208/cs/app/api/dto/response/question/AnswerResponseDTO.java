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

    @Builder
    public AnswerResponseDTO(int id, int memberId, String memberNickname, int questionId, String content, boolean isDeleted) {
        this.id = id;
        this.memberId = memberId;
        this.memberNickname = memberNickname;
        this.questionId = questionId;
        this.content = content;
        this.isDeleted = isDeleted;
    }
}
