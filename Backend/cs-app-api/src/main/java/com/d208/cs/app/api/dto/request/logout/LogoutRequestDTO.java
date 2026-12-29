package com.d208.cs.app.api.dto.request.logout;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LogoutRequestDTO {

    @Schema(description = "차단할 access token. 요청 직전에 재발급받았으면 이전 토큰을 넣음")
    private String accessToken;

    @Schema(description = "쓰지 않음. 저장된 refresh token은 항상 지움")
    private String refreshToken;

    @Builder
    public LogoutRequestDTO(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }
}
