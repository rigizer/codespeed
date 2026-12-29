package com.d208.cs.app.api.dto.response.question;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BestQuestionResponseDTO {
    @Schema(description = "카테고리 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int categoryId;
    @Schema(description = "질문 내용", example = "프로세스와 스레드의 차이는 무엇인가요?", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;
    @Schema(description = "질문 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int questionId;

    @Builder
    public BestQuestionResponseDTO(int categoryId, String title, int questionId) {
        this.categoryId = categoryId;
        this.title = title;
        this.questionId = questionId;
    }
}
