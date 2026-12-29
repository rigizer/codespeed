package com.d208.cs.app.api.dto.request.interview;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InterviewResultRequestDTO {
    @Schema(description = "면접 질문 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "면접 결과가 올바르지 않습니다")
    private Integer questionId;

    @Schema(description = "음성을 글로 바꾼 답변. 없거나 비어 있으면 오답", example = "스레드는 프로세스의 메모리를 공유합니다.")
    private String memberAnswer;

    @Schema(description = "표정 점수", example = "80", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "면접 결과가 올바르지 않습니다")
    private Integer facialScore;
}
