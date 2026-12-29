package com.d208.cs.app.api.dto.response.interview;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InterviewPlayResponseDTO {
    @Schema(description = "모의 면접 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int interviewPlayId;
    @Schema(description = "면접을 본 시각 (Unix 초)", example = "1767000000", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long createdAt;
    @Schema(description = "질문별 결과", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<InterviewSolveResponseDTO> solve;

    @Builder
    public InterviewPlayResponseDTO(int interviewPlayId, Long createdAt, List<InterviewSolveResponseDTO> solve) {
        this.interviewPlayId = interviewPlayId;
        this.createdAt = createdAt;
        this.solve = solve;
    }
}
