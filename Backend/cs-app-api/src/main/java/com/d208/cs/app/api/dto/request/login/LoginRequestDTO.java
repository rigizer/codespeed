package com.d208.cs.app.api.dto.request.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoginRequestDTO {

    @Schema(description = "소셜 로그인 토큰. 카카오는 access token, 구글은 ID 토큰", example = "소셜 로그인 토큰", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "로그인 정보가 없습니다")
    private String accessToken;

    @Schema(description = "푸시 알림을 받을 기기의 FCM 토큰", example = "FCM 토큰", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "알림 토큰이 없습니다")
    private String fcmToken;

    @Builder
    public LoginRequestDTO(String accessToken, String fcmToken) {
        this.accessToken = accessToken;
        this.fcmToken = fcmToken;
    }
}
