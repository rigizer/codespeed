package com.d208.cs.app.api.dto.response.interview;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InterviewPlayResponseDTO {
    private int interviewPlayId;
    private Long createdAt;
    private List<InterviewSolveResponseDTO> solve;

    @Builder
    public InterviewPlayResponseDTO(int interviewPlayId, Long createdAt, List<InterviewSolveResponseDTO> solve) {
        this.interviewPlayId = interviewPlayId;
        this.createdAt = createdAt;
        this.solve = solve;
    }
}
