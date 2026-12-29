package com.d208.cs.app.api.docs;

import com.d208.cs.app.api.dto.auth.LoginResponseDTO;
import com.d208.cs.app.api.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockPart;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** API 문서가 실제 주소, 보안 설정, 응답과 어긋나지 않는지 확인한다. */
@TestPropertySource(properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true", "server.servlet.context-path=/api/v1"})
class OpenApiDocumentTest extends ApiTest {
    private static final String JSON = "application/json";

    @Autowired
    private RequestMappingHandlerMapping requestMappingHandlerMapping;
    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode document;
    /** "GET /question/{id}" 형식의 이름과 문서 내용 */
    private Map<String, JsonNode> operations;

    @BeforeEach
    void readDocument() throws Exception {
        document = read(mvc.perform(request(HttpMethod.GET, "/v3/api-docs", null)).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
        operations = new TreeMap<>();
        document.path("paths").properties().forEach(path -> path.getValue().properties().forEach(operation ->
                operations.put(operation.getKey().toUpperCase() + " " + path.getKey(), operation.getValue())));
    }

    @Test
    void 화면을_열_수_있다() throws Exception {
        mvc.perform(request(HttpMethod.GET, "/swagger-ui/index.html", null)).andExpect(status().isOk());
        mvc.perform(request(HttpMethod.GET, "/v3/api-docs/swagger-config", null)).andExpect(status().isOk());
        assertThat(document.at("/servers/0/url").asString()).isEqualTo("/api/v1");
    }

    @Test
    void 실제_API가_모두_문서에_있다() {
        Set<String> mapped = requestMappingHandlerMapping.getHandlerMethods().entrySet().stream()
                .filter(entry -> entry.getValue().getBeanType().getPackageName().startsWith("com.d208"))
                .flatMap(entry -> entry.getKey().getPatternValues().stream().flatMap(path ->
                        entry.getKey().getMethodsCondition().getMethods().stream().map(method -> method + " " + path)))
                .collect(Collectors.toCollection(TreeSet::new));

        assertThat(mapped).isNotEmpty();
        assertThat(operations.keySet()).containsExactlyElementsOf(mapped);
    }

    @Test
    void 설명이_빠진_곳이_없다() {
        List<String> missing = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        Set<String> tags = document.path("tags").valueStream()
                .filter(tag -> tag.hasNonNull("description")).map(tag -> tag.path("name").asString()).collect(Collectors.toSet());

        operations.forEach((name, operation) -> {
            for (String field : List.of("summary", "description")) {
                if (operation.path(field).asString("").isBlank()) missing.add(name + " " + field);
            }
            if (!ids.add(operation.path("operationId").asString())) missing.add(name + " operationId 중복");
            if (operation.path("tags").size() != 1 || !tags.contains(operation.at("/tags/0").asString())) missing.add(name + " tag");
            operation.path("parameters").forEach(parameter -> {
                if (!parameter.hasNonNull("description")) missing.add(name + " 파라미터 " + parameter.path("name").asString());
            });
            if (!operation.path("responses").has("200")) missing.add(name + " 200");
            operation.path("responses").properties().forEach(entry -> {
                JsonNode response = resolve(entry.getValue());
                if (response.path("description").asString("").isBlank()) missing.add(name + " " + entry.getKey() + " 설명");
                String ref = response.path("content").path(JSON).path("schema").path("$ref").asString("");
                boolean isError = !entry.getKey().equals("200");
                if (ref.isEmpty() || isError != ref.endsWith("/ErrorResponse")) missing.add(name + " " + entry.getKey() + " 본문 " + ref);
            });
        });
        document.at("/components/schemas").properties().stream()
                // Page를 이루는 Spring Data의 타입
                .filter(schema -> !schema.getKey().matches("Page.*|Sort.*"))
                .forEach(schema -> schema.getValue().path("properties").properties().forEach(property -> {
                    if (!property.getValue().hasNonNull("description") && !property.getValue().has("$ref")) missing.add(schema.getKey() + "." + property.getKey());
                }));

        assertThat(missing).isEmpty();
    }

    @Test
    void 인증_주체와_요청_객체를_파라미터로_드러내지_않는다() {
        operations.forEach((name, operation) -> operation.path("parameters").forEach(parameter ->
                assertThat(parameter.path("in").asString()).as(name + " " + parameter.path("name").asString()).isEqualTo("path")));
        assertThat(document.at("/components/schemas").propertyNames()).doesNotContain("MemberDetails", "Member");
    }

    @Test
    void 자물쇠_표시가_보안_설정과_같다() throws Exception {
        for (Map.Entry<String, JsonNode> entry : operations.entrySet()) {
            String[] name = entry.getKey().split(" ");
            int status = send(HttpMethod.valueOf(name[0]), name[1].replaceAll("\\{\\w+}", "1"), null, "{}").andReturn().getResponse().getStatus();

            assertThat(entry.getValue().path("security").isEmpty()).as(entry.getKey() + " " + status).isEqualTo(status != 401);
        }
        assertThat(operations.values().stream().filter(operation -> operation.path("security").isEmpty())).hasSize(3);
    }

    @Test
    void 재발급만_refresh_token을_쓴다() throws Exception {
        LoginResponseDTO token = login(MEMBER_1);
        for (Map.Entry<String, JsonNode> entry : operations.entrySet()) {
            JsonNode security = entry.getValue().path("security");
            if (!security.isEmpty()) {
                assertThat(security).hasSize(1);
                assertThat(security.get(0).propertyNames()).as(entry.getKey())
                        .containsExactly(entry.getKey().equals("GET /members/reissue") ? "refreshToken" : "accessToken");
            }
        }
        get("/members/reissue", token.getRefreshToken()).andExpect(status().isOk());
        get("/members/reissue", token.getAccessToken()).andExpect(status().isUnauthorized());
        get("/members/info", token.getRefreshToken()).andExpect(status().isUnauthorized());
    }

    @Test
    void 프로필_수정은_multipart로_표시한다() {
        JsonNode content = operations.get("PUT /members/profile").at("/requestBody/content");
        assertThat(content.propertyNames()).containsExactly(MediaType.MULTIPART_FORM_DATA_VALUE);

        JsonNode multipart = content.path(MediaType.MULTIPART_FORM_DATA_VALUE);
        assertThat(multipart.at("/schema/properties").propertyNames()).containsExactlyInAnyOrder("profileImg", "profileRequestDTO");
        assertThat(multipart.at("/schema/properties/profileImg/format").asString()).isEqualTo("binary");
        assertThat(multipart.at("/schema/required").valueStream().map(JsonNode::asString)).containsExactly("profileRequestDTO");
        assertThat(multipart.at("/encoding/profileRequestDTO/contentType").asString()).isEqualTo(JSON);
    }

    @Test
    void 채점_요청은_필수값을_표시한다() {
        assertThat(required("QuizRequestDTO")).containsExactlyInAnyOrder("quizId", "memberAnswer");
        assertThat(required("InterviewResultRequestDTO")).containsExactlyInAnyOrder("questionId", "facialScore");
        assertThat(operations.get("POST /quiz/result").at("/requestBody/content/application~1json/schema/items/$ref").asString()).endsWith("/QuizRequestDTO");
        assertThat(operations.get("POST /interview/result").at("/requestBody/content/application~1json/schema/items/$ref").asString()).endsWith("/InterviewResultRequestDTO");
    }

    private List<String> required(String schema) {
        return document.at("/components/schemas/" + schema + "/required").valueStream().map(JsonNode::asString).toList();
    }

    @Test
    void 실제_응답이_문서의_형식과_같다() throws Exception {
        LoginResponseDTO token = login(MEMBER_1);
        String atk = token.getAccessToken();
        jdbc.update("INSERT INTO naver_clova_history (content, name) VALUES ('면접1', 'https://example.com/1.mp3')");
        external.replyChat("네");

        Set<String> checked = new TreeSet<>();
        check(checked, "GET", "/test", "/test", null, null, 200);
        check(checked, "GET", "/members/reissue", "/members/reissue", token.getRefreshToken(), null, 200);
        check(checked, "GET", "/members/info", "/members/info", atk, null, 200);
        check(checked, "GET", "/members/nickname/{nickname}/exists", "/members/nickname/tester1/exists", atk, null, 200);
        check(checked, "GET", "/question/list/{page}/{rowPerPage}/{orderBy}/{categoryFilter}", "/question/list/0/10/0/0", atk, null, 200);
        check(checked, "POST", "/question", "/question", atk, "{\"categoryId\":2,\"title\":\"새 질문\"}", 200);
        check(checked, "PATCH", "/question", "/question", atk, "{\"questionId\":1,\"categoryId\":1,\"title\":\"수정\"}", 200);
        check(checked, "GET", "/question/{id}", "/question/1", atk, null, 200);
        check(checked, "GET", "/question/best-question", "/question/best-question", atk, null, 200);
        check(checked, "GET", "/question/like/{id}", "/question/like/1", atk, null, 200);
        check(checked, "GET", "/question/bookmark/{id}", "/question/bookmark/1", atk, null, 200);
        check(checked, "GET", "/question/bookmark/{page}/{rowPerPage}", "/question/bookmark/0/10", atk, null, 200);
        check(checked, "POST", "/answer", "/answer", atk, "{\"questionId\":1,\"content\":\"새 답변\"}", 200);
        check(checked, "PATCH", "/answer", "/answer", atk, "{\"answerId\":2,\"questionId\":1,\"content\":\"수정\"}", 200);
        check(checked, "GET", "/answer/{questionId}/list/{page}/{rowPerPage}", "/answer/1/list/0/10", atk, null, 200);
        check(checked, "GET", "/answer/{id}", "/answer/1", atk, null, 200);
        check(checked, "GET", "/answer/like/{id}", "/answer/like/1", atk, null, 200);
        check(checked, "GET", "/answer/best-answer/{questionId}", "/answer/best-answer/1", atk, null, 200);
        check(checked, "GET", "/quiz/random", "/quiz/random", atk, null, 200);
        check(checked, "POST", "/quiz/result", "/quiz/result", atk, "[{\"quizId\":1,\"memberAnswer\":1}]", 200);
        check(checked, "GET", "/interview/random", "/interview/random", atk, null, 200);
        check(checked, "GET", "/interview/{interviewId}", "/interview/1", atk, null, 200);
        check(checked, "POST", "/interview/result", "/interview/result", atk, "[{\"questionId\":1,\"memberAnswer\":\"답\",\"facialScore\":80}]", 200);
        check(checked, "GET", "/interview/history/{page}/{rowPerPage}", "/interview/history/0/10", atk, null, 200);
        check(checked, "GET", "/interview/{categoryId}/{page}/{rowPerPage}", "/interview/1/0/10", atk, null, 200);
        check(checked, "GET", "/naver/clova-voice/{content}", "/naver/clova-voice/면접1", atk, null, 200);
        checkProfile(checked, atk);
        check(checked, "DELETE", "/answer/{id}", "/answer/2", atk, null, 200);
        check(checked, "DELETE", "/question/{id}", "/question/1", atk, null, 200);

        // 오류 응답
        check(checked, "GET", "/members/info", "/members/info", null, null, 401);
        check(checked, "GET", "/question/{id}", "/question/999", atk, null, 500);
        check(checked, "POST", "/answer", "/answer", atk, "{\"questionId\":999,\"content\":\"답변\"}", 404);
        check(checked, "GET", "/question/{id}", "/question/x", atk, null, 400);
        check(checked, "GET", "/interview/{interviewId}", "/interview/999", atk, null, 404);
        check(checked, "POST", "/quiz/result", "/quiz/result", atk, "[{\"quizId\":1,\"memberAnswer\":1},{\"quizId\":1,\"memberAnswer\":1}]", 400);
        check(checked, "POST", "/interview/result", "/interview/result", atk, "[{}]", 400);

        check(checked, "POST", "/members/logout", "/members/logout", atk, "{}", 200);
        check(checked, "DELETE", "/members/withdrawal", "/members/withdrawal", login(MEMBER_2).getAccessToken(), null, 200);

        // 소셜 로그인은 외부 서버의 응답이 필요해 SocialLoginTest에서 확인한다
        Set<String> rest = new TreeSet<>(operations.keySet());
        rest.removeAll(checked);
        assertThat(rest).containsExactly("POST /members/google-login", "POST /members/kakao-login");
    }

    private void check(Set<String> checked, String method, String path, String url, String token, String body, int status) throws Exception {
        String name = method + " " + path;
        HttpMethod httpMethod = HttpMethod.valueOf(method);
        byte[] response = (body == null ? mvc.perform(request(httpMethod, url, token)) : send(httpMethod, url, token, body))
                .andExpect(status().is(status)).andReturn().getResponse().getContentAsByteArray();
        compare(name, status, response);
        checked.add(name);
    }

    private void checkProfile(Set<String> checked, String token) throws Exception {
        MockPart part = new MockPart("profileRequestDTO", "{\"nickname\":\"새닉네임\",\"isBasicProfile\":true}".getBytes(StandardCharsets.UTF_8));
        part.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] response = mvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, "/api/v1/members/profile").part(part)
                        .contextPath("/api/v1").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        compare("PUT /members/profile", 200, response);
        checked.add("PUT /members/profile");
    }

    private void compare(String name, int status, byte[] body) {
        JsonNode response = resolve(operations.get(name).path("responses").path(String.valueOf(status)));
        List<String> differences = new ArrayList<>();
        compare("", response.path("content").path(JSON).path("schema"), read(body), differences);
        assertThat(differences).as(name + " " + status).isEmpty();
    }

    /** 필드 이름과 타입을 양쪽으로 비교한다. */
    private void compare(String at, JsonNode schemaOrRef, JsonNode value, List<String> differences) {
        JsonNode schema = resolve(schemaOrRef);
        if (value.isObject() && schema.has("properties")) {
            Collection<String> documented = schema.path("properties").propertyNames();
            Collection<String> actual = value.propertyNames();
            documented.stream().filter(field -> !actual.contains(field)).forEach(field -> differences.add(at + "." + field + " 응답에 없음"));
            actual.stream().filter(field -> !documented.contains(field)).forEach(field -> differences.add(at + "." + field + " 문서에 없음"));
            actual.stream().filter(documented::contains).forEach(field ->
                    compare(at + "." + field, schema.path("properties").path(field), value.path(field), differences));
            return;
        }
        if (value.isArray()) {
            for (JsonNode item : value) {
                compare(at + "[]", schema.path("items"), item, differences);
            }
        }
        String type = switch (value.getNodeType()) {
            case OBJECT -> "object";
            case ARRAY -> "array";
            case STRING -> "string";
            case BOOLEAN -> "boolean";
            case NULL -> "null";
            default -> value.isIntegralNumber() ? "integer" : "number";
        };
        JsonNode types = schema.path("type");
        boolean matches = types.isArray() ? types.valueStream().anyMatch(t -> t.asString().equals(type)) : types.asString("").equals(type);
        if (!matches) {
            differences.add(at + " 실제 " + type + ", 문서 " + schema);
        }
    }

    private JsonNode resolve(JsonNode node) {
        return node.has("$ref") ? document.at(node.path("$ref").asString().substring(1)) : node;
    }

    private JsonNode read(byte[] json) {
        return objectMapper.readTree(json);
    }
}
