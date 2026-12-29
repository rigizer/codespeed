package com.d208.cs.app.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@ToString
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BaseResponseDTO {

    @Schema(description = "본문의 상태 코드. 재발급을 빼면 HTTP 상태 코드와 같음", example = "200", requiredMode = Schema.RequiredMode.REQUIRED)
    private int status;
    @Schema(description = "상태 이름", example = "OK", requiredMode = Schema.RequiredMode.REQUIRED)
    private String statusName;
    @Schema(description = "처리 결과 안내 문구", example = "정상적으로 처리했습니다", requiredMode = Schema.RequiredMode.REQUIRED)
    private String message;
    @Schema(description = "응답 시각 (밀리초)", example = "1767000000000", requiredMode = Schema.RequiredMode.REQUIRED)
    private final Long timestamp = System.currentTimeMillis();

    public BaseResponseDTO(int status, String statusName, String message) {
        this.status = status;
        this.statusName = statusName;
        this.message = message;
    }
}
