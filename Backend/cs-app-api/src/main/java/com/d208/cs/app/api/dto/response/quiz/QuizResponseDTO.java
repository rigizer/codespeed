package com.d208.cs.app.api.dto.response.quiz;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizResponseDTO {
    private int id;
    private String question;
    private int answer;
    private String comment;

    @Builder
    public QuizResponseDTO(int id, String question, int answer, String comment) {
        this.id = id;
        this.question = question;
        this.answer = answer;
        this.comment = comment;
    }
}
