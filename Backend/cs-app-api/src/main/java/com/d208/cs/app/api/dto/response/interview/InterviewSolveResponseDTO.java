package com.d208.cs.app.api.dto.response.interview;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InterviewSolveResponseDTO {
    @Schema(description = "면접 질문 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int interviewId;
    @Getter(onMethod_ = @Schema(description = "정답 여부", example = "true", requiredMode = Schema.RequiredMode.REQUIRED))
    private boolean isCorrect;
    @Schema(description = "표정 점수", example = "80", requiredMode = Schema.RequiredMode.REQUIRED)
    private int facialScore;

    @Builder
    public InterviewSolveResponseDTO(int interviewId, boolean isCorrect, int facialScore) {
        this.interviewId = interviewId;
        this.isCorrect = isCorrect;
        this.facialScore = facialScore;
    }
}
