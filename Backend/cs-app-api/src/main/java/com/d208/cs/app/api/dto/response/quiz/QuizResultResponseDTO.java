package com.d208.cs.app.api.dto.response.quiz;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizResultResponseDTO {
    private int correctCnt;
    private int expIncrease;
    private List<Integer> expMax;
    private int currentLevel;
    private int currentExp;

    @Builder
    public QuizResultResponseDTO(int correctCnt, int expIncrease, List<Integer> expMax, int currentLevel, int currentExp) {
        this.correctCnt = correctCnt;
        this.expIncrease = expIncrease;
        this.expMax = expMax;
        this.currentLevel = currentLevel;
        this.currentExp = currentExp;
    }
}
