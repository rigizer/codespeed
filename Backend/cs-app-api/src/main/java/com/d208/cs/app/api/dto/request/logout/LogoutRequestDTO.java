package com.d208.cs.app.api.dto.request.logout;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LogoutRequestDTO {


    @Schema(description = "엑세스 토큰", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String atk;

    @Schema(description = "리프레시 토큰", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String rtk;

    @Builder
    public LogoutRequestDTO(String atk, String rtk) {
        this.atk = atk;
        this.rtk = rtk;
    }
}