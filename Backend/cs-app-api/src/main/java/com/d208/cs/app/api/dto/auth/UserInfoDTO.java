package com.d208.cs.app.api.dto.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
public class UserInfoDTO {

    private String email;
    private String profileImg;
    private String nickname;

    @Builder
    public UserInfoDTO(String email, String profileImg, String nickname) {
        this.email = email;
        this.profileImg = profileImg;
        this.nickname = nickname;
    }
}
