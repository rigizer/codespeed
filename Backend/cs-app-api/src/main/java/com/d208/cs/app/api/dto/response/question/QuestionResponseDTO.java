package com.d208.cs.app.api.dto.response.question;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuestionResponseDTO {
    private int id;
    private int memberId;
    private String memberNickname;
    private int categoryId;
    private String title;
    private boolean isDeleted;

    @Builder
    public QuestionResponseDTO(int id, int memberId, String memberNickname, int categoryId, String title, boolean isDeleted) {
        this.id = id;
        this.memberId = memberId;
        this.memberNickname = memberNickname;
        this.categoryId = categoryId;
        this.title = title;
        this.isDeleted = isDeleted;
    }
}
