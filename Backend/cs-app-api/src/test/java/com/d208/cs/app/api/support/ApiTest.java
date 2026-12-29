package com.d208.cs.app.api.support;

import com.d208.cs.app.api.dto.auth.LoginResponseDTO;
import com.d208.cs.app.api.service.jwt.JwtService;
import com.d208.cs.common.repository.member.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Utilities;

import static org.mockito.Mockito.when;

/** 외부 서비스를 모두 대역으로 바꾸고 실제 필터와 컨트롤러를 거쳐 호출하는 테스트의 공통 설정 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(ApiTest.Fakes.class)
@Sql("/reset.sql")
public abstract class ApiTest {
    protected static final int MEMBER_1 = 1; // GOOGLE
    protected static final int MEMBER_2 = 2; // KAKAO
    protected static final FakeExternalServer external = new FakeExternalServer();

    @Autowired
    protected MockMvc mvc;
    @Autowired
    protected JdbcTemplate jdbc;
    @Autowired
    protected FakeRedisDao redis;
    @Autowired
    protected JwtService jwtService;
    @Autowired
    protected MemberRepository memberRepository;
    @MockitoBean
    protected S3Client s3Client;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        // 다른 테스트의 컨텍스트가 테이블을 다시 만들어도 영향을 받지 않도록 별도 DB를 쓴다
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:apitest;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;IGNORECASE=TRUE;DATABASE_TO_LOWER=TRUE");
        registry.add("openai.chatgpt.api-url", () -> external.url("/chat"));
        registry.add("cloud.naver.clova.api-url", () -> external.url("/tts"));
        registry.add("login.kakao.api-url", () -> external.url(""));
        registry.add("login.kakao.app-id", () -> "12345");
        registry.add("rate-limit.interview.limit", () -> "3");
        registry.add("rate-limit.tts.limit", () -> "3");
    }

    @TestConfiguration
    static class Fakes {
        @Bean
        @Primary
        FakeRedisDao fakeRedisDao() {
            return new FakeRedisDao();
        }
    }

    @BeforeEach
    void resetFakes() {
        redis.clear();
        external.reset();
        when(s3Client.utilities()).thenReturn(S3Utilities.builder().region(Region.AP_NORTHEAST_2).build());
    }

    protected LoginResponseDTO login(int memberId) {
        return jwtService.createTokenByLogin(memberRepository.findById(memberId).orElseThrow(), true);
    }

    protected MockHttpServletRequestBuilder request(HttpMethod method, String path, String token) {
        MockHttpServletRequestBuilder builder = MockMvcRequestBuilders.request(method, "/api/v1" + path).contextPath("/api/v1");
        return token == null ? builder : builder.header("Authorization", "Bearer " + token);
    }

    protected ResultActions get(String path, String token) throws Exception {
        return mvc.perform(request(HttpMethod.GET, path, token));
    }

    protected ResultActions send(HttpMethod method, String path, String token, String json) throws Exception {
        return mvc.perform(request(method, path, token).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
