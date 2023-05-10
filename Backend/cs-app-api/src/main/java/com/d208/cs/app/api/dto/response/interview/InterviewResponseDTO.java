package com.d208.cs.app.api.dto.response.interview;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InterviewResponseDTO {
    private int questionId;
    private String title;
    private String content;

    @Builder
    public InterviewResponseDTO(int questionId, String title, String content) {
        this.questionId = questionId;
        this.title = title;
        this.content = content;
    }
}
