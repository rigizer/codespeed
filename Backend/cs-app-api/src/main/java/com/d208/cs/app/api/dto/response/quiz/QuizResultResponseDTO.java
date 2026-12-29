package com.d208.cs.app.api.dto.response.quiz;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizResultResponseDTO {
    @Schema(description = "맞힌 문제 수", example = "7", requiredMode = Schema.RequiredMode.REQUIRED)
    private int correctCnt;
    @Schema(description = "맞힌 문제로 얻는 경험치. 최고 레벨이면 실제로는 오르지 않음", example = "35", requiredMode = Schema.RequiredMode.REQUIRED)
    private int expIncrease;
    @Schema(description = "레벨별로 필요한 경험치. 최고 레벨은 0", example = "[100, 200, 300, 400, 0]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Integer> expMax;
    @Schema(description = "채점하기 전 레벨", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int currentLevel;
    @Schema(description = "채점하기 전 경험치", example = "20", requiredMode = Schema.RequiredMode.REQUIRED)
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
