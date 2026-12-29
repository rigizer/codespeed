package com.d208.cs.app.api.dto.response.interview;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InterviewResponseDTO {
    @Schema(description = "면접 질문 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int questionId;
    @Schema(description = "면접 질문", example = "프로세스와 스레드의 차이", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;
    @Schema(description = "모범 답안. 랜덤 목록에서는 null", example = "스레드는 프로세스의 메모리를 공유합니다.", types = {"string", "null"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Builder
    public InterviewResponseDTO(int questionId, String title, String content) {
        this.questionId = questionId;
        this.title = title;
        this.content = content;
    }
}
