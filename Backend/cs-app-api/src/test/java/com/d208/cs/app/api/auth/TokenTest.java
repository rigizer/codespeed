package com.d208.cs.app.api.auth;

import com.d208.cs.app.api.dto.auth.LoginResponseDTO;
import com.d208.cs.app.api.support.ApiTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpMethod;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(OutputCaptureExtension.class)
class TokenTest extends ApiTest {

    @Test
    void 재발급은_accessToken만_주고_refreshToken을_바꾸지_않는다() throws Exception {
        String rtk = login(MEMBER_1).getRefreshToken();

        // 앱은 accessToken만 저장하므로 같은 refreshToken으로 다시 재발급할 수 있어야 한다
        for (int i = 0; i < 2; i++) {
            get("/members/reissue", rtk)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                    .andExpect(jsonPath("$.data.refreshToken").isEmpty());
        }
    }

    @Test
    void accessToken으로는_재발급할_수_없다() throws Exception {
        get("/members/reissue", login(MEMBER_1).getAccessToken())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void 저장된_값과_다른_refreshToken은_거부한다() throws Exception {
        String rtk = login(MEMBER_1).getRefreshToken();
        redis.setValues("tester1@example.com GOOGLE", "other-token");

        // 앱이 처리하던 만료 응답과 같은 형식
        get("/members/reissue", rtk)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.data.isExist").value(true))
                .andExpect(jsonPath("$.data.accessToken").isEmpty());
    }

    @Test
    void refreshToken은_재발급에만_쓸_수_있다() throws Exception {
        get("/members/info", login(MEMBER_1).getRefreshToken()).andExpect(status().isUnauthorized());
    }

    @Test
    void 로그아웃하면_헤더의_토큰을_차단한다() throws Exception {
        LoginResponseDTO token = login(MEMBER_1);

        // 토큰이 재발급된 뒤 재시도하면 본문에는 옛 토큰이 들어 있을 수 있다
        send(HttpMethod.POST, "/members/logout", token.getAccessToken(), "{\"accessToken\":\"old\",\"refreshToken\":\"old\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        get("/members/info", token.getAccessToken()).andExpect(status().isUnauthorized());
        get("/members/reissue", token.getRefreshToken()).andExpect(jsonPath("$.data.accessToken").doesNotExist());
    }

    @Test
    void 서명의_표기만_바꾼_토큰도_로그아웃하면_차단한다() throws Exception {
        String atk = login(MEMBER_1).getAccessToken();
        // Base64 마지막 글자의 남는 비트는 해석할 때 무시되어 글자를 바꿔도 같은 서명이 된다
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
        int last = alphabet.indexOf(atk.charAt(atk.length() - 1));
        String sameToken = atk.substring(0, atk.length() - 1) + alphabet.charAt(last ^ 1);

        send(HttpMethod.POST, "/members/logout", atk, "{}").andExpect(status().isOk());

        get("/members/info", sameToken).andExpect(status().isUnauthorized());
    }

    @Test
    void 로그아웃하고_바로_다시_로그인할_수_있다() throws Exception {
        String before = login(MEMBER_1).getAccessToken();
        send(HttpMethod.POST, "/members/logout", before, "{}").andExpect(status().isOk());

        get("/members/info", login(MEMBER_1).getAccessToken()).andExpect(status().isOk());
    }

    @Test
    void 탈퇴하면_토큰을_차단하고_알림_토큰을_지운다(CapturedOutput output) throws Exception {
        LoginResponseDTO token = login(MEMBER_2);

        mvc.perform(request(HttpMethod.DELETE, "/members/withdrawal", token.getAccessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(1));

        assertThat(jwtService.isBlocked(token.getAccessToken())).isTrue();
        assertThat(jdbc.queryForObject("SELECT is_leave FROM member WHERE id = 2", Boolean.class)).isTrue();
        assertThat(jdbc.queryForObject("SELECT fcm_token FROM member WHERE id = 2", String.class)).isNull();
        assertThat(output).doesNotContain(token.getAccessToken());
        get("/members/info", token.getAccessToken()).andExpect(status().isUnauthorized());
    }

    @Test
    void 탈퇴한_회원의_토큰은_거부한다() throws Exception {
        LoginResponseDTO token = login(MEMBER_1);
        jdbc.update("UPDATE member SET is_leave = TRUE WHERE id = 1");

        get("/members/info", token.getAccessToken()).andExpect(status().isUnauthorized());
        get("/members/reissue", token.getRefreshToken()).andExpect(status().isUnauthorized());
    }

    @Test
    void 없는_회원의_토큰은_401이다() throws Exception {
        String atk = login(MEMBER_1).getAccessToken();
        jdbc.update("UPDATE member SET email = 'changed@example.com' WHERE id = 1");

        get("/members/info", atk).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "x", "Bearer", "Bearer ", "Bearer a.b.c", "Bearer null", "Basic dGVzdDp0ZXN0"})
    void 잘못된_Authorization_헤더는_401이다(String header) throws Exception {
        mvc.perform(request(HttpMethod.GET, "/members/info", null).header("Authorization", header))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("UNAUTHORIZED"));
    }

    @Test
    void 재시도로_헤더가_두_개여도_첫_번째_토큰을_쓴다() throws Exception {
        String atk = login(MEMBER_1).getAccessToken();

        mvc.perform(request(HttpMethod.GET, "/members/info", atk).header("Authorization", "Bearer old"))
                .andExpect(status().isOk());
    }
}
