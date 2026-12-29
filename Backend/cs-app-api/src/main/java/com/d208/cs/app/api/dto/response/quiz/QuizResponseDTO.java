package com.d208.cs.app.api.dto.response.quiz;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizResponseDTO {
    @Schema(description = "퀴즈 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int id;
    @Schema(description = "문제", example = "스택은 먼저 넣은 데이터가 먼저 나온다.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String question;
    @Schema(description = "정답 (1: O, 0: X)", example = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private int answer;
    @Schema(description = "해설", example = "스택은 나중에 넣은 데이터가 먼저 나옵니다.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String comment;

    @Builder
    public QuizResponseDTO(int id, String question, int answer, String comment) {
        this.id = id;
        this.question = question;
        this.answer = answer;
        this.comment = comment;
    }
}
