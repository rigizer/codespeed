package com.d208.cs.app.api.service.member;

import com.d208.cs.app.api.dto.auth.UserInfoDTO;
import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.type.Provider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpClient;
import java.time.Duration;

/** 앱이 카카오에서 받은 access token으로 회원 정보를 조회한다. */
@Slf4j
@Component
public class KakaoLoginClient {
    // 앱은 로그인 응답을 5초까지만 기다린다
    private static final Duration TIMEOUT = Duration.ofSeconds(2);

    private final RestClient restClient;
    private final String appId;

    public KakaoLoginClient(@Value("${login.kakao.api-url}") String apiUrl, @Value("${login.kakao.app-id}") String appId) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
        requestFactory.setReadTimeout(TIMEOUT);
        this.restClient = RestClient.builder().baseUrl(apiUrl).requestFactory(requestFactory).build();
        this.appId = appId.trim();
    }

    public UserInfoDTO getUserInfo(String accessToken) {
        if (appId.isEmpty()) {
            log.error("KAKAO_APP_ID가 설정되지 않아 카카오 로그인을 거부합니다. 카카오 개발자 콘솔의 숫자 앱 ID를 설정하세요.");
            throw new ServiceException(HttpStatus.SERVICE_UNAVAILABLE, "카카오 로그인을 사용할 수 없습니다");
        }

        // 다른 앱이 발급받은 토큰으로 로그인하지 못하게 한다
        String tokenAppId = get("/v1/user/access_token_info", accessToken).path("app_id").asString("");
        if (!appId.equals(tokenAppId)) {
            log.warn("이 앱에서 발급받지 않은 카카오 토큰입니다. app_id={}", tokenAppId);
            throw new ServiceException(HttpStatus.UNAUTHORIZED, "카카오 로그인 정보가 유효하지 않습니다");
        }

        JsonNode account = get("/v2/user/me", accessToken).path("kakao_account");
        String email = account.path("email").asString("");
        if (email.isBlank()) {
            throw new ServiceException(HttpStatus.BAD_REQUEST, "카카오 계정의 이메일 제공에 동의해야 로그인할 수 있습니다");
        }
        if (!account.path("is_email_valid").asBoolean(false) || !account.path("is_email_verified").asBoolean(false)) {
            throw new ServiceException(HttpStatus.BAD_REQUEST, "카카오 계정의 이메일을 인증한 뒤 다시 로그인해 주세요");
        }

        return UserInfoDTO.builder()
                .email(email)
                .nickname(account.path("profile").path("nickname").asString(""))
                .profileImg(account.path("profile").path("profile_image_url").asString(null))
                .provider(Provider.KAKAO)
                .build();
    }

    private JsonNode get(String path, String accessToken) {
        try {
            JsonNode body = restClient.get()
                    .uri(path)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .body(JsonNode.class);
            if (body == null) {
                throw new RestClientException("응답 본문이 없습니다");
            }
            return body;
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.BadRequest e) {
            throw new ServiceException(HttpStatus.UNAUTHORIZED, "카카오 로그인 정보가 유효하지 않습니다");
        } catch (RestClientException e) {
            throw new ServiceException(HttpStatus.SERVICE_UNAVAILABLE, "카카오 서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요", e);
        }
    }
}
