package com.d208.cs.app.api.dto.response.interview;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InterviewResultResponseDTO {
    @Schema(description = "면접 질문 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int questionId;
    @Getter(onMethod_ = @Schema(description = "정답 여부", example = "true", requiredMode = Schema.RequiredMode.REQUIRED))
    private boolean isCorrect;
    @Schema(description = "모범 답안", example = "스레드는 프로세스의 메모리를 공유합니다.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String comment;

    @Builder
    public InterviewResultResponseDTO(int questionId, boolean isCorrect, String comment) {
        this.questionId = questionId;
        this.isCorrect = isCorrect;
        this.comment = comment;
    }
}
