package com.d208.cs.app.api.quiz;

import com.d208.cs.app.api.support.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class QuizTest extends ApiTest {

    @Test
    void 열_문제를_채점하고_경험치를_준다() throws Exception {
        result(IntStream.rangeClosed(1, 10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.correctCnt").value(10))
                .andExpect(jsonPath("$.data.currentExp").value(0)); // 앱은 증가 전 값을 기준으로 화면을 그린다

        assertThat(exp()).isEqualTo(50);
    }

    @Test
    void 열_문제를_넘게_보내면_거부한다() throws Exception {
        result(IntStream.rangeClosed(1, 11)).andExpect(status().isBadRequest());
        assertThat(exp()).isZero();
    }

    @Test
    void 같은_문제를_여러_번_보내면_거부한다() throws Exception {
        result(IntStream.generate(() -> 1).limit(5)).andExpect(status().isBadRequest());
        assertThat(exp()).isZero();
    }

    @Test
    void 문제_응답에는_정답이_들어_있다() throws Exception {
        // 앱이 정답을 받아 화면에서 바로 채점한다
        get("/quiz/random", login(MEMBER_1).getAccessToken())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].answer").value(1));
    }

    private ResultActions result(IntStream quizIds) throws Exception {
        return send(HttpMethod.POST, "/quiz/result", login(MEMBER_1).getAccessToken(), quizIds
                .mapToObj(id -> "{\"quizId\":" + id + ",\"memberAnswer\":1}")
                .collect(Collectors.joining(",", "[", "]")));
    }

    private int exp() {
        return jdbc.queryForObject("SELECT exp FROM member WHERE id = 1", Integer.class);
    }
}
