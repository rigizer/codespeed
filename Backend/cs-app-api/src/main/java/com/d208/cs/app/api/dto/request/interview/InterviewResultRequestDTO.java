package com.d208.cs.app.api.dto.request.interview;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InterviewResultRequestDTO {
    @NotNull
    private int questionId;

    @NotNull
    private String memberAnswer;

    @NotNull
    private int facialScore;
}
