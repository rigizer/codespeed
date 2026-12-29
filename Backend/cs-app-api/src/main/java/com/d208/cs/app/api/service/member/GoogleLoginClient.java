package com.d208.cs.app.api.service.member;

import com.d208.cs.app.api.dto.auth.UserInfoDTO;
import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.type.Provider;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Objects;

/** 앱이 구글에서 받은 ID 토큰을 검증하고 회원 정보를 읽는다. */
@Component
public class GoogleLoginClient {
    private final GoogleIdTokenVerifier verifier;

    public GoogleLoginClient(@Value("${login.google.client-id}") String clientId) {
        verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                .setAudience(List.of(clientId))
                .build();
    }

    public UserInfoDTO getUserInfo(String idTokenString) {
        GoogleIdToken idToken = verify(idTokenString);
        if (idToken == null || !Boolean.TRUE.equals(idToken.getPayload().getEmailVerified())) {
            throw invalidToken();
        }

        GoogleIdToken.Payload payload = idToken.getPayload();
        return UserInfoDTO.builder()
                .email(payload.getEmail())
                .profileImg((String) payload.get("picture"))
                .nickname(Objects.toString(payload.get("family_name"), "") + Objects.toString(payload.get("given_name"), ""))
                .provider(Provider.GOOGLE)
                .build();
    }

    private GoogleIdToken verify(String idTokenString) {
        GoogleIdToken idToken;
        try {
            idToken = GoogleIdToken.parse(verifier.getJsonFactory(), idTokenString);
        } catch (IOException | IllegalArgumentException e) {
            throw invalidToken(); // JWT 형식이 아님
        }
        try {
            return verifier.verify(idToken) ? idToken : null;
        } catch (GeneralSecurityException e) {
            throw invalidToken();
        } catch (IOException e) {
            throw new ServiceException(HttpStatus.SERVICE_UNAVAILABLE, "구글 서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요", e);
        }
    }

    private static ServiceException invalidToken() {
        return new ServiceException(HttpStatus.UNAUTHORIZED, "구글 로그인 정보가 유효하지 않습니다");
    }
}
