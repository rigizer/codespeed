package com.d208.cs.app.api.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@ToString
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoginResponseDTO {

    @Schema(description = "access token (30분). 탈퇴한 회원이거나 재발급에 실패하면 null", types = {"string", "null"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String accessToken;
    @Schema(description = "refresh token (2주). 로그인에 성공할 때만 있음", types = {"string", "null"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String refreshToken;
    @Schema(description = "토큰 앞에 붙이는 값", example = "Bearer", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tokenType;
    @Schema(description = "이미 가입한 회원인지 여부", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isExist;
    @Schema(description = "탈퇴한 지 1시간이 지나지 않은 회원인지 여부. 재발급에서는 null", example = "false", types = {"boolean", "null"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isLeft;

    @Builder
    public LoginResponseDTO(String accessToken, String refreshToken, Boolean isExist, Boolean isLeft) {
        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.refreshToken = refreshToken;
        this.isExist = isExist;
        this.isLeft = isLeft;
    }
}
