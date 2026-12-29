package com.d208.cs.app.api.question;

import com.d208.cs.app.api.support.ApiTest;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 카테고리마다 화면에 보이는 좋아요 수가 가장 많은 질문을 고르는지 확인한다. */
class BestQuestionTest extends ApiTest {
    private String token;

    @BeforeEach
    void setUp() {
        token = login(MEMBER_1).getAccessToken();
        jdbc.update("DELETE FROM answer");
        jdbc.update("DELETE FROM question");
        jdbc.update("INSERT INTO member (id, email, provider, role, nickname, level, exp, is_leave) VALUES (3, 'tester3@example.com', 'KAKAO', 'ROLE_USER', 'tester3', 1, 0, FALSE)");
    }

    @Test
    void 좋아요가_가장_많은_질문을_고른다() throws Exception {
        question(11, 1, 1);
        question(12, 1, 3);
        question(13, 1, 0);
        question(21, 2, 2);
        question(22, 2, 1);

        assertThat(best("questionId")).containsExactly(12, 21);
        assertThat(best("categoryId")).containsExactly(1, 2);
        assertThat(best("title")).containsExactly("질문12", "질문21");
    }

    @Test
    void 좋아요_수가_같으면_최신_질문을_고른다() throws Exception {
        question(11, 1, 2);
        question(12, 1, 2);
        question(13, 1, 1);
        question(21, 2, 0);
        question(22, 2, 0);

        assertThat(best("questionId")).containsExactly(12, 22);
    }

    @Test
    void 삭제된_질문은_고르지_않는다() throws Exception {
        question(11, 1, 1);
        question(12, 1, 3);
        question(21, 2, 1);
        jdbc.update("UPDATE question SET is_deleted = TRUE WHERE id IN (12, 21)");

        assertThat(best("questionId")).containsExactly(11);
    }

    @Test
    void 질문이_없는_카테고리는_뺀다() throws Exception {
        question(21, 2, 0);

        assertThat(best("questionId")).containsExactly(21);
        assertThat(best("categoryId")).containsExactly(2);
    }

    @Test
    void 모든_카테고리에_질문이_없으면_빈_목록이다() throws Exception {
        assertThat(best("questionId")).isEmpty();
    }

    @Test
    void 중복_저장된_좋아요는_한_개로_센다() throws Exception {
        jdbc.execute("ALTER TABLE question_like DROP CONSTRAINT IF EXISTS uk_question_like_member");
        question(11, 1, 2);
        question(12, 1, 0);
        for (int i = 0; i < 3; i++) {
            jdbc.update("INSERT INTO question_like (member_id, question_id) VALUES (1, 12)");
        }

        assertThat(best("questionId")).containsExactly(11);
    }

    private void question(int id, int categoryId, int likes) {
        jdbc.update("INSERT INTO question (id, member_id, category_id, title, is_deleted) VALUES (?, 1, ?, ?, FALSE)", id, categoryId, "질문" + id);
        for (int memberId = 1; memberId <= likes; memberId++) {
            jdbc.update("INSERT INTO question_like (member_id, question_id) VALUES (?, ?)", memberId, id);
        }
    }

    private List<Object> best(String field) throws Exception {
        String body = get("/question/best-question", token).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.data[*]." + field);
    }
}
