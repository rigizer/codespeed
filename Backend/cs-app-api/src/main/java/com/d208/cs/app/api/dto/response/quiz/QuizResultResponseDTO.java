package com.d208.cs.app.api.dto.response.quiz;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizResultResponseDTO {
    private int correctCnt;
    private int expIncrease;

    @Builder
    public QuizResultResponseDTO(int correctCnt, int expIncrease) {
        this.correctCnt = correctCnt;
        this.expIncrease = expIncrease;
    }
}
