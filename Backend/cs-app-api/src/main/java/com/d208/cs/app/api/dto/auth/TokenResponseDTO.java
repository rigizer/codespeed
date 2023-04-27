package com.d208.cs.app.api.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@ToString
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TokenResponseDTO {

    @Schema(description = "access 토큰")
    private String accessToken;
    @Schema(description = "refresh 토큰")
    private String refreshToken;
    @Schema(description = "Bearer(토큰 접두어)")
    private String tokenType;
    @Schema(description = "false(boolean type)")
    private Boolean isExist;

    @Builder
    public TokenResponseDTO(String accessToken, String refreshToken, Boolean isExist) {
        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.refreshToken = refreshToken;
        this.isExist = isExist;
    }
}
