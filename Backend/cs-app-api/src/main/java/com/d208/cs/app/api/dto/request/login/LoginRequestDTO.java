package com.d208.cs.app.api.dto.request.login;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoginRequestDTO {

    @NotNull(message = "로그인 정보가 없습니다")
    private String accessToken;

    @NotNull(message = "알림 토큰이 없습니다")
    private String fcmToken;

    @Builder
    public LoginRequestDTO(String accessToken, String fcmToken) {
        this.accessToken = accessToken;
        this.fcmToken = fcmToken;
    }
}
