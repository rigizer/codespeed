package com.d208.cs.app.api.member;

import com.d208.cs.app.api.support.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProfileTest extends ApiTest {
    private static final byte[] PNG = HexFormat.of().parseHex("89504e470d0a1a0a0000000d49484452");

    private String token;

    @BeforeEach
    void login() {
        token = login(MEMBER_1).getAccessToken();
    }

    @ParameterizedTest
    @CsvSource({
            "89504e470d0a1a0a0000000d49484452, image/png, png",
            "ffd8ffe000104a464946000101000001, image/jpeg, jpg",
            "474946383961010001000000000000ff, image/gif, gif",
            "524946462400000057454250565038ff, image/webp, webp",
            "0000001866747970686569630000000068656963, image/heic, heic",
            "000000186674797061766966000000006d696631, image/avif, avif"
    })
    void 앱이_보내는_형식은_내용으로_판별해_저장한다(String hex, String contentType, String extension) throws Exception {
        // 앱은 Content-Type을 항상 image/*로 보낸다
        change("{\"nickname\":\"tester1\",\"isBasicProfile\":false}", HexFormat.of().parseHex(hex), "휴가 사진.php")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        PutObjectRequest uploaded = uploaded();
        assertThat(uploaded.contentType()).isEqualTo(contentType);
        assertThat(uploaded.key()).startsWith("image/").endsWith("." + extension).doesNotContain("휴가", "php");
        assertThat(jdbc.queryForObject("SELECT profile_img FROM member WHERE id = 1", String.class)).endsWith(uploaded.key());
    }

    @ParameterizedTest
    @ValueSource(strings = {"<html><script>alert(1)</script></html>", "<svg xmlns='http://www.w3.org/2000/svg'/>", "x"})
    void 이미지가_아니면_거부한다(String content) throws Exception {
        change("{\"isBasicProfile\":false}", content.getBytes(StandardCharsets.UTF_8), "a.png").andExpect(status().isBadRequest());

        verify(s3Client, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM aws_s3_history", Integer.class)).isZero();
    }

    @Test
    void isBasicProfile이_없어도_500이_나지_않는다() throws Exception {
        change("{\"nickname\":\"새닉네임\"}", null, null).andExpect(status().isOk());

        assertThat(nickname()).isEqualTo("새닉네임");
    }

    @Test
    void 이미_쓰는_닉네임으로_바꿀_수_없다() throws Exception {
        change("{\"nickname\":\"tester2\",\"isBasicProfile\":false}", null, null).andExpect(status().isConflict());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "아홉글자가넘는닉네임", "a b", "<b>"})
    void 규칙에_맞지_않는_닉네임은_거부한다(String nickname) throws Exception {
        change("{\"nickname\":\"" + nickname + "\",\"isBasicProfile\":false}", null, null).andExpect(status().isBadRequest());
    }

    @Test
    void 닉네임을_바꾸지_않으면_규칙을_검사하지_않는다() throws Exception {
        // 서버가 만든 닉네임은 8자보다 길거나 공백이 있을 수 있다
        jdbc.update("UPDATE member SET nickname = '홍 길동입니다1234567' WHERE id = 1");

        change("{\"nickname\":\"홍 길동입니다1234567\",\"isBasicProfile\":false}", PNG, "a.png").andExpect(status().isOk());
    }

    @Test
    void 프로필을_바꾸는_동안_오른_경험치를_덮어쓰지_않는다() throws Exception {
        when(s3Client.putObject(any(Consumer.class), any(RequestBody.class))).thenAnswer(invocation -> {
            jdbc.update("UPDATE member SET exp = 50 WHERE id = 1");
            return null;
        });

        change("{\"nickname\":\"새닉네임\",\"isBasicProfile\":false}", PNG, "a.png").andExpect(status().isOk());

        assertThat(jdbc.queryForObject("SELECT exp FROM member WHERE id = 1", Integer.class)).isEqualTo(50);
        assertThat(nickname()).isEqualTo("새닉네임");
    }

    @Test
    void multipart가_아니면_415로_거부한다() throws Exception {
        send(HttpMethod.PUT, "/members/profile", token, "{\"nickname\":\"새닉네임\",\"isBasicProfile\":false}")
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.message").value("지원하지 않는 요청 형식입니다"));

        assertThat(nickname()).isEqualTo("tester1");
    }

    @Test
    void 이미지_없이_앱이_보내는_형식도_받는다() throws Exception {
        MockMultipartFile part = new MockMultipartFile("profileRequestDTO", null, "application/json; charset=UTF-8",
                "{\"nickname\":\"새닉네임\",\"isBasicProfile\":false}".getBytes(StandardCharsets.UTF_8));
        mvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, "/api/v1/members/profile").file(part)
                        .contentType(MediaType.parseMediaType("multipart/form-data; boundary=app-boundary"))
                        .contextPath("/api/v1").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        assertThat(nickname()).isEqualTo("새닉네임");
    }

    private ResultActions change(String json, byte[] image, String fileName) throws Exception {
        MockMultipartHttpServletRequestBuilder builder = MockMvcRequestBuilders.multipart(HttpMethod.PUT, "/api/v1/members/profile");
        builder.file(new MockMultipartFile("profileRequestDTO", "", "application/json", json.getBytes(StandardCharsets.UTF_8)));
        if (image != null) {
            builder.file(new MockMultipartFile("profileImg", fileName, "image/*", image));
        }
        builder.contextPath("/api/v1");
        builder.header("Authorization", "Bearer " + token);
        return mvc.perform(builder);
    }

    @SuppressWarnings("unchecked")
    private PutObjectRequest uploaded() {
        ArgumentCaptor<Consumer<PutObjectRequest.Builder>> captor = ArgumentCaptor.forClass(Consumer.class);
        verify(s3Client).putObject(captor.capture(), any(RequestBody.class));
        PutObjectRequest.Builder builder = PutObjectRequest.builder();
        captor.getValue().accept(builder);
        return builder.build();
    }

    private String nickname() {
        return jdbc.queryForObject("SELECT nickname FROM member WHERE id = 1", String.class);
    }
}
