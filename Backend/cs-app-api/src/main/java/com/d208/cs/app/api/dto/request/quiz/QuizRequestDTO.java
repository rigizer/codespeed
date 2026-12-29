package com.d208.cs.app.api.dto.request.quiz;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuizRequestDTO {
    @Schema(description = "퀴즈 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "퀴즈 결과가 올바르지 않습니다")
    private Integer quizId;

    @Schema(description = "고른 답 (1: O, 그 밖의 값: X)", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "퀴즈 결과가 올바르지 않습니다")
    private Integer memberAnswer;
}
