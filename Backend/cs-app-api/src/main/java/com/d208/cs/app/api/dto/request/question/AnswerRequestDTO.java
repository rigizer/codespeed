package com.d208.cs.app.api.dto.request.question;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnswerRequestDTO {
    @Schema(description = "답변 ID. 수정할 때만 필요", example = "1")
    private int answerId;

    @Schema(description = "질문 ID. 수정할 때는 쓰지 않음", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "null은(는) 사용할 수 없습니다")
    private int questionId;

    @Schema(description = "답변 내용. 200자 이하", example = "스레드는 프로세스의 메모리를 공유합니다.", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "null은(는) 사용할 수 없습니다")
    @NotBlank(message = "글 내용이(가) 없습니다")
    @Size(max = 200, message = "200자를 초과할 수 없습니다")
    private String content;
}
