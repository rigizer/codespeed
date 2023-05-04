package com.d208.cs.app.api.dto.response.interview;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InterviewResultResponseDTO {
    private int questionId;
    private boolean isCorrect;
    private String comment;

    @Builder
    public InterviewResultResponseDTO(int questionId, boolean isCorrect, String comment) {
        this.questionId = questionId;
        this.isCorrect = isCorrect;
        this.comment = comment;
    }
}
