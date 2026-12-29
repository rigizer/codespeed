package com.d208.cs.app.api.dto.request.member;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProfileRequestDTO {
    @Schema(description = "닉네임. 한글, 영문, 숫자 8자 이하. 없거나 지금과 같으면 바꾸지 않음", example = "코드스피드")
    private String nickname;

    @Schema(description = "true면 기본 이미지로 변경", example = "false")
    private Boolean isBasicProfile;

    @Builder
    public ProfileRequestDTO(String nickname, Boolean isBasicProfile) {
        this.nickname = nickname;
        this.isBasicProfile = isBasicProfile;
    }
}
