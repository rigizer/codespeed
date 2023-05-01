package com.d208.cs.app.api.dto.request.quiz;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuizRequestDTO {
    @NotNull
    private int quizId;

    @NotNull
    private int memberAnswer;
}
