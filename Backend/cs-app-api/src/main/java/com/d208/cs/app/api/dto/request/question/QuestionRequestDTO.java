package com.d208.cs.app.api.dto.request.question;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuestionRequestDTO {
    private int questionId;

    @NotNull(message = "null은(는) 사용할 수 없습니다")
    private int categoryId;

    @NotNull(message = "null은(는) 사용할 수 없습니다")
    @NotBlank(message = "글 내용이(가) 없습니다")
    @Max(value = 200, message = "200 Bytes을(를) 초과할 수 없습니다")
    private String title;
}
