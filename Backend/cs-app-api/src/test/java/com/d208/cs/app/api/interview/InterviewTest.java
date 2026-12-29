package com.d208.cs.app.api.interview;

import com.d208.cs.app.api.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

import java.io.File;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class InterviewTest extends ApiTest {
    private String token;

    @BeforeEach
    void login() {
        token = login(MEMBER_1).getAccessToken();
        external.replyChat("네");
        external.reply("/tts", 200, "ID3");
    }

    @Test
    void 채점_결과를_보낸_순서대로_돌려준다() throws Exception {
        result(answers(1, 2, 3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].questionId").value(1))
                .andExpect(jsonPath("$.data[0].correct").value(true))
                .andExpect(jsonPath("$.data[2].comment").value("모범답안3"));

        assertThat(count("interview_solve_history")).isEqualTo(3);
    }

    @Test
    void 채점은_마지막_세_개만_한다() throws Exception {
        // 앱은 면접을 다시 시작하면 지난 답변까지 이어서 보내므로 거부하지 않고 최근 답변만 채점한다
        result(answers(1, 2, 3, 2, 3, 4))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].questionId").value(2))
                .andExpect(jsonPath("$.data[2].questionId").value(4));

        assertThat(external.requests("/chat")).hasSize(3);
    }

    @Test
    void 긴_답변은_채점_전에_자른다() throws Exception {
        result("[{\"questionId\":1,\"memberAnswer\":\"" + "가".repeat(5000) + "\",\"facialScore\":70}]").andExpect(status().isOk());

        assertThat(external.requests("/chat").getFirst().body())
                .contains("가".repeat(500))
                .doesNotContain("가".repeat(501))
                .contains("max_completion_tokens");
    }

    @Test
    void 답변이_없으면_호출하지_않고_오답_처리한다() throws Exception {
        result("[{\"questionId\":1,\"memberAnswer\":null,\"facialScore\":70},{\"questionId\":2,\"memberAnswer\":\" \",\"facialScore\":70}]")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].correct").value(false))
                .andExpect(jsonPath("$.data[1].correct").value(false));

        assertThat(external.requests("/chat")).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"네, true", "예., true", "'네, 맞습니다', true", "아니오, false", "'아니오. 예를 들면 다릅니다', false", "'그렇네요', false", "**네**, true", "“네”, true", "**아니오**, false"})
    void 첫_단어로만_정답을_판단한다(String reply, boolean correct) throws Exception {
        external.replyChat(reply);

        result(answers(1)).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].correct").value(correct));
    }

    @Test
    void 채점하지_못하면_오답으로_저장하지_않는다() throws Exception {
        external.replyChat("");
        result(answers(1)).andExpect(status().isInternalServerError());

        external.reply("/chat", 500, "{\"error\":\"secret detail\"}");
        result(answers(1)).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("답변을 채점하지 못했습니다. 잠시 후 다시 시도해 주세요"));

        assertThat(count("interview_play_history")).isZero();
    }

    @Test
    void 채점_이력이_중복돼도_500이_나지_않는다() throws Exception {
        result(answers(1)).andExpect(status().isOk());
        jdbc.update("""
                INSERT INTO chat_gpt_history (content, message, prompt_tokens, completion_tokens, total_tokens)
                SELECT content, message, prompt_tokens, completion_tokens, total_tokens FROM chat_gpt_history""");

        result(answers(1)).andExpect(status().isOk());
        assertThat(external.requests("/chat")).hasSize(1);
    }

    @Test
    void 채점_요청은_회원별로_제한한다() throws Exception {
        for (int i = 0; i < 3; i++) {
            result(answers(1)).andExpect(status().isOk());
        }

        result(answers(1)).andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.status").value(429));
        send(HttpMethod.POST, "/interview/result", login(MEMBER_2).getAccessToken(), answers(1)).andExpect(status().isOk());
    }

    @Test
    void 음성은_등록된_질문만_만든다() throws Exception {
        get("/naver/clova-voice/아무 문장", token).andExpect(status().isBadRequest());
        assertThat(external.requests("/tts")).isEmpty();

        get("/naver/clova-voice/면접1", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.voiceUrl").value(org.hamcrest.Matchers.endsWith(".mp3")));
    }

    @Test
    void 음성_파일을_서버에_남기지_않는다() throws Exception {
        get("/naver/clova-voice/면접1", token).andExpect(status().isOk());

        assertThat(new File(".").list((dir, name) -> name.endsWith(".mp3"))).isEmpty();
    }

    @Test
    void 음성_이력이_중복돼도_500이_나지_않는다() throws Exception {
        jdbc.update("INSERT INTO naver_clova_history (content, name) VALUES ('면접1', 'https://example.com/1.mp3'), ('면접1', 'https://example.com/2.mp3')");

        get("/naver/clova-voice/면접1", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.voiceUrl").value("https://example.com/1.mp3"));
    }

    @Test
    void 새_음성_생성은_회원별로_제한한다() throws Exception {
        for (int i = 1; i <= 3; i++) {
            get("/naver/clova-voice/면접" + i, token).andExpect(status().isOk());
        }

        get("/naver/clova-voice/면접4", token).andExpect(status().isTooManyRequests());
        get("/naver/clova-voice/면접1", token).andExpect(status().isOk()); // 이미 만든 음성은 제한하지 않는다
    }

    @Test
    void ChatGPT를_직접_호출하는_주소는_없다() throws Exception {
        get("/chatgpt/hello", token).andExpect(status().isNotFound());
        assertThat(external.requests("/chat")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"memberAnswer\":\"답변\",\"facialScore\":70}",
            "{\"questionId\":null,\"memberAnswer\":\"답변\",\"facialScore\":70}",
            "{\"questionId\":2,\"memberAnswer\":\"답변\"}",
            "{\"questionId\":2,\"memberAnswer\":\"답변\",\"facialScore\":null}",
            "null"
    })
    void 필수값이_없는_항목이_있으면_채점하지_않고_거부한다(String item) throws Exception {
        result("[{\"questionId\":1,\"memberAnswer\":\"답변\",\"facialScore\":70}," + item + "]")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("면접 결과가 올바르지 않습니다"));

        assertThat(external.requests("/chat")).isEmpty();
        assertThat(count("interview_play_history")).isZero();
    }

    @Test
    void 앱이_보내는_값은_모두_받는다() throws Exception {
        // 앱은 말하지 않으면 답변을 빈 문자열로, 얼굴을 찾지 못하면 표정 점수를 0으로 보낸다
        result("[{\"questionId\":1,\"memberAnswer\":\"\",\"facialScore\":0},{\"questionId\":2,\"facialScore\":100}]")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].correct").value(false))
                .andExpect(jsonPath("$.data[1].correct").value(false));

        // 결과 화면에서 앱이 다시 만들어지면 답변 없이 보낼 수 있다
        result("[]").andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(0));
    }

    private ResultActions result(String json) throws Exception {
        return send(HttpMethod.POST, "/interview/result", token, json);
    }

    private static String answers(int... questionIds) {
        return IntStream.of(questionIds)
                .mapToObj(id -> "{\"questionId\":" + id + ",\"memberAnswer\":\"답변\",\"facialScore\":70}")
                .collect(Collectors.joining(",", "[", "]"));
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }
}
