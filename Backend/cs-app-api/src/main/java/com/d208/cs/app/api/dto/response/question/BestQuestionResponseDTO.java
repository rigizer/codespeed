package com.d208.cs.app.api.dto.response.question;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BestQuestionResponseDTO {
    private int categoryId;
    private String title;
    private int questionId;

    @Builder
    public BestQuestionResponseDTO(int categoryId, String title, int questionId) {
        this.categoryId = categoryId;
        this.title = title;
        this.questionId = questionId;
    }
}
