package com.d208.cs.app.api.dto.request.member;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProfileRequestDTO {
    @Schema(
            description = "닉네임",
            required = true,
            type = "String"
    )
    private String nickname;

    @Schema(
            description = "기본 프로필로 변경 여부",
            required = true,
            type = "Boolean"
    )
    private Boolean isBasicProfile;

    @Builder
    public ProfileRequestDTO(String nickname, Boolean isBasicProfile) {
        this.nickname = nickname;
        this.isBasicProfile = isBasicProfile;
    }
}
