package com.d208.cs.app.api.config.openapi;

import com.d208.cs.app.api.config.AppConfig;
import io.swagger.v3.core.util.ObjectMapperFactory;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.PathContainer;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * API 문서의 공통 부분. API마다 다른 내용은 컨트롤러가 구현하는 {@code *Api} 인터페이스에 적는다.
 * 오류 응답의 설명에는 실제 message 값을 {@value #MESSAGE_SEPARATOR}로 이어 적고, 본문 형식과 공통 오류는 여기서 채운다.
 */
@Configuration
@ConditionalOnProperty("springdoc.api-docs.enabled")
public class OpenApiConfig {
    public static final String ACCESS_TOKEN = "accessToken";
    public static final String REFRESH_TOKEN = "refreshToken";

    private static final String MESSAGE_SEPARATOR = " / ";
    private static final String ERROR_RESPONSE = "ErrorResponse";
    private static final String UNAUTHORIZED = "Unauthorized";
    private static final String JSON = org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
    private static final String MULTIPART = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;
    private static final long TIMESTAMP = 1767000000000L;

    @Bean
    public OpenAPI openApi(@Value("${server.servlet.context-path:/}") String contextPath) {
        // 서버의 JSON 변환 규칙(spring.jackson.use-jackson2-defaults)과 맞춘다. 다르면 응답에 없는 필드가 스키마에 섞인다.
        ObjectMapperFactory.setJackson2Compatibility(true);
        return new OpenAPI()
                .info(new Info()
                        .title("CodeSpeed API")
                        .version("v1")
                        .description("""
                                CS 기술 면접 학습 앱 CodeSpeed의 서버 API입니다.

                                - 자물쇠가 있는 API는 `Authorization: Bearer <토큰>` 헤더가 필요합니다. 재발급만 refresh token을 쓰고 나머지는 access token을 씁니다.
                                - 성공 응답은 `data`에 결과를 담습니다. 오류 응답은 `data` 없이 `message`에 안내 문구를 담습니다.
                                - 게시물이 없거나 작성자가 아닌 경우처럼 앱이 문구를 그대로 보여 주는 업무 오류는 HTTP 500으로 응답합니다."""))
                .addServersItem(new Server().url(contextPath))
                .components(new Components()
                        .addSecuritySchemes(ACCESS_TOKEN, bearer("로그인하거나 재발급받은 access token"))
                        .addSecuritySchemes(REFRESH_TOKEN, bearer("로그인할 때 받은 refresh token. 재발급에만 씁니다."))
                        .addSchemas(ERROR_RESPONSE, errorSchema())
                        .addResponses(UNAUTHORIZED, unauthorized()));
    }

    @Bean
    public GlobalOpenApiCustomizer commonResponses() {
        return openApi -> openApi.getPaths().forEach((path, item) ->
                item.readOperations().forEach(operation -> customize(operation, isPublic(path))));
    }

    private static void customize(Operation operation, boolean isPublic) {
        ApiResponses responses = operation.getResponses();
        if (operation.getRequestBody() != null && operation.getRequestBody().getContent().containsKey(MULTIPART)) {
            // 주소는 JSON도 받게 되어 있지만 파트를 읽으므로 실제로는 multipart만 처리한다
            operation.getRequestBody().getContent().keySet().retainAll(Set.of(MULTIPART));
        }
        if (hasTypedInput(operation)) {
            addMessage(responses, HttpStatus.BAD_REQUEST, "요청 형식이 올바르지 않습니다");
        }
        addMessage(responses, HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다. 잠시 후 다시 시도해 주세요");
        responses.forEach((code, response) -> {
            HttpStatus status = HttpStatus.valueOf(Integer.parseInt(code));
            if (status.isError()) {
                response.setContent(errorContent(status, response.getDescription().split(MESSAGE_SEPARATOR)));
            }
        });

        if (!isPublic) {
            if (operation.getSecurity() == null) {
                operation.addSecurityItem(new SecurityRequirement().addList(ACCESS_TOKEN));
            }
            responses.addApiResponse("401", new ApiResponse().$ref(UNAUTHORIZED));
        }
        // 상태 코드 순서로 보여 준다
        Map<String, ApiResponse> sorted = new LinkedHashMap<>();
        responses.keySet().stream().sorted().forEach(code -> sorted.put(code, responses.get(code)));
        responses.clear();
        responses.putAll(sorted);
    }

    /** 인증 여부는 보안 설정의 공개 주소 목록으로 판단한다. */
    private static boolean isPublic(String path) {
        return Arrays.stream(AppConfig.ALLOWED_ENDPOINT)
                .anyMatch(pattern -> PathPatternParser.defaultInstance.parse(pattern).matches(PathContainer.parsePath(path)));
    }

    /** 본문이나 숫자 파라미터가 있으면 형식이 틀렸을 때 400으로 응답한다. */
    private static boolean hasTypedInput(Operation operation) {
        return operation.getRequestBody() != null || operation.getParameters() != null
                && operation.getParameters().stream().anyMatch(parameter -> isInteger(parameter.getSchema()));
    }

    private static boolean isInteger(Schema<?> schema) {
        return "integer".equals(schema.getType()) || schema.getTypes() != null && schema.getTypes().contains("integer");
    }

    private static void addMessage(ApiResponses responses, HttpStatus status, String message) {
        String code = String.valueOf(status.value());
        ApiResponse response = responses.get(code);
        if (response == null) {
            responses.addApiResponse(code, new ApiResponse().description(message));
        } else {
            response.setDescription(response.getDescription() + MESSAGE_SEPARATOR + message);
        }
    }

    private static Content errorContent(HttpStatus status, String... messages) {
        MediaType mediaType = new MediaType().schema(new Schema<>().$ref(ERROR_RESPONSE));
        for (String message : messages) {
            mediaType.addExamples(message, new Example().value(error(status, status.name(), message)));
        }
        return new Content().addMediaType(JSON, mediaType);
    }

    private static ApiResponse unauthorized() {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        MediaType mediaType = new MediaType().schema(new Schema<>().$ref(ERROR_RESPONSE));
        for (String reason : List.of("만료된 토큰입니다.", "유효하지 않은 토큰입니다.")) {
            mediaType.addExamples(reason, new Example().value(error(status, reason, status.name())));
        }
        mediaType.addExamples("토큰 없음", new Example().value(error(status, null, status.name())));
        return new ApiResponse()
                .description("토큰이 없거나 만료되었거나 유효하지 않음. 다른 오류와 달리 error에 이유가, message에 UNAUTHORIZED가 들어갑니다.")
                .content(new Content().addMediaType(JSON, mediaType));
    }

    private static Map<String, Object> error(HttpStatus status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", TIMESTAMP);
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        return body;
    }

    private static Schema<?> errorSchema() {
        Schema<?> error = new Schema<>().description("상태 이름. 토큰 오류에서는 이유이며, 토큰이 없으면 null");
        error.setTypes(new LinkedHashSet<>(List.of("string", "null")));
        return new ObjectSchema()
                .description("오류 응답")
                .addProperty("timestamp", new IntegerSchema().format("int64").description("응답 시각 (밀리초)"))
                .addProperty("status", new IntegerSchema().format("int32").description("HTTP 상태 코드"))
                .addProperty("error", error)
                .addProperty("message", new StringSchema().description("안내 문구"))
                .required(List.of("timestamp", "status", "error", "message"));
    }

    private static SecurityScheme bearer(String description) {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description(description);
    }
}
