package com.d208.cs.app.api.question;

import com.d208.cs.app.api.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BoardTest extends ApiTest {
    private String token;

    @BeforeEach
    void login() {
        token = login(MEMBER_1).getAccessToken();
    }

    @Test
    void 좋아요와_북마크가_중복돼도_500이_나지_않는다() throws Exception {
        duplicate("question_like", "question_id");
        duplicate("question_bookmark", "question_id");
        duplicate("answer_like", "answer_id");

        get("/question/list/0/10/0/0", token).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[1].like").value(true))
                .andExpect(jsonPath("$.data.content[1].likeCnt").value(1))
                .andExpect(jsonPath("$.data.content[1].bookmark").value(true))
                .andExpect(jsonPath("$.data.content[1].answerCnt").value(1))
                .andExpect(jsonPath("$.data.content[1].writer").value(true))
                .andExpect(jsonPath("$.data.content[0].like").value(false));
        get("/question/1", token).andExpect(status().isOk());
        get("/question/bookmark/0/10", token).andExpect(status().isOk());
        get("/answer/1/list/0/10", token).andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].likeCnt").value(1));
        get("/answer/1", token).andExpect(status().isOk());
        get("/answer/best-answer/1", token).andExpect(status().isOk());

        // 취소하면 중복된 행을 모두 지운다
        get("/question/like/1", token).andExpect(status().isOk()).andExpect(jsonPath("$.data").value(false));
        get("/question/bookmark/1", token).andExpect(status().isOk()).andExpect(jsonPath("$.data").value(false));
        get("/answer/like/1", token).andExpect(status().isOk()).andExpect(jsonPath("$.data").value(false));
        for (String table : new String[]{"question_like", "question_bookmark", "answer_like"}) {
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class)).isZero();
        }
        get("/question/like/1", token).andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void 회원이_중복돼도_500이_나지_않는다() throws Exception {
        jdbc.execute("ALTER TABLE member DROP CONSTRAINT IF EXISTS uk_member_email_provider");
        jdbc.update("""
                INSERT INTO member (email, provider, role, nickname, level, exp, is_leave)
                SELECT email, provider, role, nickname, level, exp, is_leave FROM member WHERE id = 1""");

        get("/members/info", token).andExpect(status().isOk());
        get("/members/nickname/tester1/exists", token).andExpect(status().isOk()).andExpect(jsonPath("$.data").value(true));
        jdbc.update("DELETE FROM member WHERE id > 2");
    }

    @Test
    void 삭제_안내_문구가_대상과_같다() throws Exception {
        jdbc.update("UPDATE answer SET member_id = 1 WHERE id = 1");

        mvc.perform(request(HttpMethod.DELETE, "/answer/1", token)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("답변을 정상적으로 삭제했습니다"));
        mvc.perform(request(HttpMethod.DELETE, "/question/1", token)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("질문을 정상적으로 삭제했습니다"));
    }

    @ParameterizedTest
    @CsvSource({"99, 99", "100, 100", "1000000, 100"})
    void 페이지_크기는_100까지다(int requested, int size) throws Exception {
        get("/question/list/0/" + requested + "/0/0", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.size").value(size));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    void 빈_글은_저장하지_않는다(String text) throws Exception {
        send(HttpMethod.POST, "/question", token, question(text)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("글 내용이(가) 없습니다"));
        send(HttpMethod.POST, "/answer", token, answer(text)).andExpect(status().isBadRequest());
    }

    @Test
    void 글은_200자까지_저장한다() throws Exception {
        send(HttpMethod.POST, "/question", token, question("가".repeat(200))).andExpect(status().isOk());
        send(HttpMethod.POST, "/answer", token, answer("가".repeat(200))).andExpect(status().isOk());

        send(HttpMethod.POST, "/question", token, question("가".repeat(201))).andExpect(status().isBadRequest());
        send(HttpMethod.PATCH, "/answer", token, answer("가".repeat(201))).andExpect(status().isBadRequest());
    }

    @Test
    void 없거나_삭제된_질문에는_답변을_등록할_수_없다() throws Exception {
        jdbc.update("UPDATE question SET is_deleted = TRUE WHERE id = 2");

        for (int questionId : new int[]{999, 2}) {
            send(HttpMethod.POST, "/answer", token, "{\"questionId\":" + questionId + ",\"content\":\"답변\"}")
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.message").value("존재하지 않는 질문입니다"));
        }
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM answer", Integer.class)).isEqualTo(1);
    }

    private void duplicate(String table, String column) {
        jdbc.execute("ALTER TABLE " + table + " DROP CONSTRAINT IF EXISTS uk_" + table + "_member");
        jdbc.update("INSERT INTO " + table + " (member_id, " + column + ") VALUES (1, 1), (1, 1)");
    }

    private static String question(String title) {
        return "{\"categoryId\":1,\"title\":\"" + title + "\"}";
    }

    private static String answer(String content) {
        return "{\"answerId\":1,\"questionId\":1,\"content\":\"" + content + "\"}";
    }
}
