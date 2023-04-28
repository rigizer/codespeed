package com.d208.cs.app.api.dto.request.login;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoginRequestDTO {

    private String accessToken;
    private String fcmToken;

    @Builder
    public LoginRequestDTO(String accessToken, String fcmToken) {
        this.accessToken = accessToken;
        this.fcmToken = fcmToken;
    }
}
