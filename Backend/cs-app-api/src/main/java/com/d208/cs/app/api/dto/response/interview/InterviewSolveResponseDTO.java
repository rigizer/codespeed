package com.d208.cs.app.api.dto.response.interview;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InterviewSolveResponseDTO {
    private int interviewId;
    private boolean isCorrect;
    private int facialScore;

    @Builder
    public InterviewSolveResponseDTO(int interviewId, boolean isCorrect, int facialScore) {
        this.interviewId = interviewId;
        this.isCorrect = isCorrect;
        this.facialScore = facialScore;
    }
}
