package com.d208.cs.app.api.dto.request.logout;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LogoutRequestDTO {


    @Schema(description = "access_token")
    private String atk;

    @Schema(example = "refresh_token")
    private String rtk;

    @Builder
    public LogoutRequestDTO(String atk, String rtk) {
        this.atk = atk;
        this.rtk = rtk;
    }
}
