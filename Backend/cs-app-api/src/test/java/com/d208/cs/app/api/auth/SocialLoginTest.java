package com.d208.cs.app.api.auth;

import com.d208.cs.app.api.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(OutputCaptureExtension.class)
class SocialLoginTest extends ApiTest {
    private static final String TOKEN_INFO = "/v1/user/access_token_info";
    private static final String USER_INFO = "/v2/user/me";

    @BeforeEach
    void kakao() {
        external.reply(TOKEN_INFO, 200, "{\"id\":1,\"expires_in\":7199,\"app_id\":12345}");
        kakaoUser("tester2@example.com", true, true);
    }

    @Test
    @Tag("kakao")
    void 카카오_로그인은_토큰을_발급한다(CapturedOutput output) throws Exception {
        kakaoLogin()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.data.isExist").value(true))
                .andExpect(jsonPath("$.data.isLeft").value(false));

        assertThat(fcmToken(2)).isEqualTo("new-fcm");
        assertThat(output).doesNotContain("tester2@example.com");
    }

    @Test
    @Tag("kakao")
    void 처음_로그인하면_회원을_만든다() throws Exception {
        kakaoUser("new@example.com", true, true);

        kakaoLogin().andExpect(status().isOk()).andExpect(jsonPath("$.data.isExist").value(false));

        assertThat(jdbc.queryForObject("SELECT nickname FROM member WHERE email = 'new@example.com'", String.class)).startsWith("카카오");
    }

    @Test
    @Tag("kakao")
    void 다른_앱이_발급받은_카카오_토큰은_거부한다() throws Exception {
        external.reply(TOKEN_INFO, 200, "{\"id\":1,\"expires_in\":7199,\"app_id\":99999}");

        kakaoLogin().andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        assertThat(external.requests(USER_INFO)).isEmpty();
    }

    @Test
    @Tag("kakao")
    void 유효하지_않은_카카오_토큰은_401이다() throws Exception {
        external.reply(TOKEN_INFO, 401, "{\"msg\":\"this access token does not exist\",\"code\":-401}");

        kakaoLogin().andExpect(status().isUnauthorized());
    }

    @Test
    @Tag("kakao")
    void 인증되지_않은_이메일은_거부한다() throws Exception {
        kakaoUser("tester2@example.com", true, false);
        kakaoLogin().andExpect(status().isBadRequest());

        kakaoUser("tester2@example.com", false, true);
        kakaoLogin().andExpect(status().isBadRequest());
    }

    @Test
    @Tag("kakao")
    void 이메일이나_프로필_동의가_없어도_500이_나지_않는다() throws Exception {
        external.reply(USER_INFO, 200, "{\"id\":1,\"kakao_account\":{\"email_needs_agreement\":true}}");
        kakaoLogin().andExpect(status().isBadRequest());

        external.reply(USER_INFO, 200, "{\"id\":1,\"kakao_account\":{\"email\":\"noprofile@example.com\",\"is_email_valid\":true,\"is_email_verified\":true}}");
        kakaoLogin().andExpect(status().isOk());
    }

    @Test
    @Tag("kakao")
    void 탈퇴_후_1시간_안에_로그인해도_대기_시간이_늘어나지_않는다() throws Exception {
        long leftAt = Instant.now().getEpochSecond() - 1800;
        jdbc.update("UPDATE member SET is_leave = TRUE, fcm_token = NULL, updated_at = ? WHERE id = 2", leftAt);

        kakaoLogin()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isLeft").value(true))
                .andExpect(jsonPath("$.data.isExist").value(false))
                .andExpect(jsonPath("$.data.refreshToken").isEmpty());

        assertThat(jdbc.queryForObject("SELECT updated_at FROM member WHERE id = 2", Long.class)).isEqualTo(leftAt);
        assertThat(fcmToken(2)).isNull();
    }

    @Test
    @Tag("kakao")
    void 탈퇴_후_1시간이_지나면_새_회원으로_가입한다() throws Exception {
        String longEmail = "a".repeat(38) + "@example.com"; // 이메일 컬럼 길이(50)를 채운 경우
        jdbc.update("UPDATE member SET email = ?, is_leave = TRUE, updated_at = ? WHERE id = 2", longEmail, Instant.now().getEpochSecond() - 7200);
        kakaoUser(longEmail, true, true);

        kakaoLogin().andExpect(status().isOk()).andExpect(jsonPath("$.data.isExist").value(false));

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM member WHERE email = ?", Integer.class, longEmail)).isEqualTo(1);
    }

    @Test
    void 유효하지_않은_구글_토큰은_401이다() throws Exception {
        send(HttpMethod.POST, "/members/google-login", null, "{\"accessToken\":\"not-a-token\",\"fcmToken\":\"new-fcm\"}")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    private ResultActions kakaoLogin() throws Exception {
        return send(HttpMethod.POST, "/members/kakao-login", null, "{\"accessToken\":\"kakao-token\",\"fcmToken\":\"new-fcm\"}");
    }

    private void kakaoUser(String email, boolean valid, boolean verified) {
        external.reply(USER_INFO, 200, """
                {"id":1,"kakao_account":{"email":"%s","is_email_valid":%s,"is_email_verified":%s,
                 "profile":{"nickname":"카카오","profile_image_url":"https://example.com/p.png"}}}""".formatted(email, valid, verified));
    }

    private String fcmToken(int memberId) {
        return jdbc.queryForObject("SELECT fcm_token FROM member WHERE id = ?", String.class, memberId);
    }
}
