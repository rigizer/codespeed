package com.d208.cs.app.api.handler;

import com.d208.cs.app.api.support.ApiTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ErrorResponseTest extends ApiTest {
    /** 클래스 이름이나 라이브러리의 영어 메시지가 없는 안내 문구 */
    private static final String KOREAN_ONLY = "[^a-zA-Z]+";

    @ParameterizedTest
    @CsvSource({
            "/question/list/0/x/0/0, 400, BAD_REQUEST",
            "/nope, 404, NOT_FOUND",
            "/interview/history/-1/10, 500, INTERNAL_SERVER_ERROR",
            "/question/list/0/10/0/abc, 500, INTERNAL_SERVER_ERROR"
    })
    void 내부_메시지를_가리고_형식과_상태_코드는_유지한다(String path, int status, String error) throws Exception {
        masked(get(path, login(MEMBER_1).getAccessToken()), status, error);
    }

    @Test
    void 잘못된_본문과_메서드도_내부_메시지를_가린다() throws Exception {
        String token = login(MEMBER_1).getAccessToken();
        masked(send(HttpMethod.POST, "/question", token, "{bad"), 400, "BAD_REQUEST");
        masked(send(HttpMethod.POST, "/question", token, "{\"categoryId\":\"abc\",\"title\":\"z\"}"), 400, "BAD_REQUEST");
        masked(send(HttpMethod.POST, "/members/info", token, "{}"), 405, "METHOD_NOT_ALLOWED");
        masked(send(HttpMethod.POST, "/members/kakao-login", null, "{\"fcmToken\":\"x\"}"), 400, "BAD_REQUEST");
    }

    @ParameterizedTest
    @CsvSource({
            "/question/999, 500, 존재하지 않는 게시물입니다",
            "/interview/999, 404, 해당하는 인터뷰 질문을 찾을 수 없습니다"
    })
    void 앱이_보여주는_업무_메시지는_유지한다(String path, int status, String message) throws Exception {
        get(path, login(MEMBER_1).getAccessToken())
                .andExpect(status().is(status))
                .andExpect(jsonPath("$.message").value(message));
    }

    @Test
    void 작성자가_아니면_기존_메시지를_준다() throws Exception {
        send(HttpMethod.PATCH, "/question", login(MEMBER_1).getAccessToken(), "{\"questionId\":2,\"categoryId\":1,\"title\":\"x\"}")
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("작성자가 아닙니다"));
    }

    private void masked(ResultActions result, int status, String error) throws Exception {
        result.andExpect(status().is(status))
                .andExpect(jsonPath("$.timestamp").isNumber())
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.error").value(error))
                .andExpect(jsonPath("$.message").value(matchesPattern(KOREAN_ONLY)));
    }
}
