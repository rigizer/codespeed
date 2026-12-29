package com.d208.cs.app.api.question;

import com.d208.cs.app.api.support.ApiTest;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 질문과 답변 목록이 화면에 보이는 좋아요 수, 답변 수 순서로 정렬되는지 확인한다. */
class BoardSortTest extends ApiTest {
    private static final int LATEST = 0;
    private static final int LIKE = 1;
    private static final int ANSWER = 2;

    @Autowired
    private EntityManagerFactory entityManagerFactory;
    private String token;

    @BeforeEach
    void setUp() {
        token = login(MEMBER_1).getAccessToken();
        jdbc.update("DELETE FROM answer");
        jdbc.update("DELETE FROM question");
        for (int id = 3; id <= 6; id++) {
            jdbc.update("INSERT INTO member (id, email, provider, role, nickname, level, exp, is_leave) VALUES (?, ?, 'KAKAO', 'ROLE_USER', ?, 1, 0, FALSE)",
                    id, "tester" + id + "@example.com", "tester" + id);
        }
    }

    @Test
    void 좋아요순은_답변_수의_영향을_받지_않는다() throws Exception {
        question(11, 1, 5, 1);
        question(12, 1, 2, 3); // 두 수를 곱하면 6이라 11번보다 앞에 오던 글
        question(13, 1, 0, 6);

        assertThat(ids("/question/list/0/10/" + LIKE + "/0")).containsExactly(11, 12, 13);
        assertThat(values("/question/list/0/10/" + LIKE + "/0", "likeCnt")).containsExactly(5, 2, 0);
    }

    @Test
    void 답변순은_좋아요_수의_영향을_받지_않는다() throws Exception {
        question(11, 1, 1, 5);
        question(12, 1, 3, 2);
        question(13, 1, 6, 0);

        assertThat(ids("/question/list/0/10/" + ANSWER + "/0")).containsExactly(11, 12, 13);
        assertThat(values("/question/list/0/10/" + ANSWER + "/0", "answerCnt")).containsExactly(5, 2, 0);
    }

    @Test
    void 삭제된_답변은_세지_않는다() throws Exception {
        question(11, 1, 0, 2);
        question(12, 1, 0, 3);
        jdbc.update("UPDATE answer SET is_deleted = TRUE WHERE question_id = 12");
        question(13, 1, 0, 1);

        assertThat(ids("/question/list/0/10/" + ANSWER + "/0")).containsExactly(11, 13, 12);
        assertThat(values("/question/list/0/10/" + ANSWER + "/0", "answerCnt")).containsExactly(2, 1, 0);
    }

    @ParameterizedTest
    @ValueSource(ints = {LATEST, LIKE, ANSWER})
    void 개수가_같으면_최신순이고_페이지가_바뀌어도_겹치거나_빠지지_않는다(int orderBy) throws Exception {
        for (int id = 11; id <= 17; id++) {
            question(id, 1, 1, 1);
        }

        List<Integer> ids = new ArrayList<>();
        for (int page = 0; page < 4; page++) {
            ids.addAll(ids("/question/list/" + page + "/2/" + orderBy + "/0"));
        }
        assertThat(ids).containsExactly(17, 16, 15, 14, 13, 12, 11);
    }

    @Test
    void 카테고리로_거른_목록도_같은_기준으로_정렬하고_전체_개수를_센다() throws Exception {
        question(11, 1, 5, 1);
        question(12, 1, 2, 3);
        question(13, 2, 6, 0);
        question(14, 1, 0, 6);
        question(15, 1, 6, 6);
        jdbc.update("UPDATE question SET is_deleted = TRUE WHERE id = 15");

        assertThat(ids("/question/list/0/10/" + LIKE + "/1")).containsExactly(11, 12, 14);
        assertThat(ids("/question/list/0/10/" + ANSWER + "/1")).containsExactly(14, 12, 11);
        assertThat(ids("/question/list/0/10/" + LIKE + "/1,2")).containsExactly(13, 11, 12, 14);

        String page = body("/question/list/0/2/" + LIKE + "/1");
        assertThat(JsonPath.<Integer>read(page, "$.data.totalElements")).isEqualTo(3);
        assertThat(JsonPath.<Integer>read(page, "$.data.totalPages")).isEqualTo(2);
        assertThat(ids("/question/list/1/2/" + LIKE + "/1")).containsExactly(14);
    }

    @Test
    void 북마크_목록은_최신순이고_전체_개수를_센다() throws Exception {
        question(11, 1, 5, 3);
        question(12, 1, 0, 0);
        question(13, 1, 2, 2);
        jdbc.update("INSERT INTO question_bookmark (member_id, question_id) VALUES (1, 11), (2, 11), (2, 12), (1, 13)");

        assertThat(ids("/question/bookmark/0/10")).containsExactly(13, 11);
        assertThat(ids("/question/bookmark/1/1")).containsExactly(11);
        assertThat(JsonPath.<Integer>read(body("/question/bookmark/0/1"), "$.data.totalElements")).isEqualTo(2);
    }

    @Test
    void 답변_목록과_베스트_답변은_화면에_보이는_좋아요_수로_정한다() throws Exception {
        question(11, 1, 0, 3);
        jdbc.execute("ALTER TABLE answer_like DROP CONSTRAINT IF EXISTS uk_answer_like_member");
        List<Integer> answers = jdbc.queryForList("SELECT id FROM answer WHERE question_id = 11 ORDER BY id", Integer.class);
        like("answer_like", "answer_id", answers.get(0), 2);
        // 예전에 중복 저장된 좋아요는 화면에서 한 개로 보인다
        for (int i = 0; i < 3; i++) {
            jdbc.update("INSERT INTO answer_like (member_id, answer_id) VALUES (1, ?)", answers.get(1));
        }

        assertThat(ids("/answer/11/list/0/10")).containsExactly(answers.get(0), answers.get(1), answers.get(2));
        assertThat(values("/answer/11/list/0/10", "likeCnt")).containsExactly(2, 1, 0);
        assertThat(JsonPath.<Integer>read(body("/answer/best-answer/11"), "$.data.id")).isEqualTo(answers.get(0));
    }

    @Test
    void 글이_많아져도_쿼리_수가_늘지_않는다() throws Exception {
        for (int id = 11; id <= 30; id++) {
            question(id, 1, 1, 1);
        }

        assertThat(queries("/question/list/0/20/" + LIKE + "/0")).isEqualTo(queries("/question/list/0/2/" + LIKE + "/0"));
    }

    private void question(int id, int categoryId, int likes, int answers) {
        jdbc.update("INSERT INTO question (id, member_id, category_id, title, is_deleted) VALUES (?, 1, ?, ?, FALSE)", id, categoryId, "질문" + id);
        like("question_like", "question_id", id, likes);
        for (int i = 0; i < answers; i++) {
            jdbc.update("INSERT INTO answer (member_id, question_id, content, is_deleted) VALUES (1, ?, '답변', FALSE)", id);
        }
    }

    private void like(String table, String column, int id, int likes) {
        for (int memberId = 1; memberId <= likes; memberId++) {
            jdbc.update("INSERT INTO " + table + " (member_id, " + column + ") VALUES (?, ?)", memberId, id);
        }
    }

    private String body(String path) throws Exception {
        return get(path, token).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private List<Integer> ids(String path) throws Exception {
        return values(path, "id");
    }

    private List<Integer> values(String path, String field) throws Exception {
        return JsonPath.read(body(path), "$.data.content[*]." + field);
    }

    private long queries(String path) throws Exception {
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        body(path);
        long count = statistics.getPrepareStatementCount();
        statistics.setStatisticsEnabled(false);
        return count;
    }
}
