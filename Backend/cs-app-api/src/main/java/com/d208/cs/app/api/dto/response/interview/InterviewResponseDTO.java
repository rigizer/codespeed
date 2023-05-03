package com.d208.cs.app.api.dto.response.interview;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InterviewResponseDTO {
    private int questionId;
    private String title;

    @Builder
    public InterviewResponseDTO(int questionId, String title) {
        this.questionId = questionId;
        this.title = title;
    }
}
