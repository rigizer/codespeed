package com.d208.cs.app.api.auth;

import com.d208.cs.app.api.service.jwt.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtKeyTest {

    @Test
    void 서명_키가_32바이트보다_짧으면_기동하지_않는다() {
        String shortKey = "a".repeat(31);

        assertThatThrownBy(() -> init(shortKey))
                .hasStackTraceContaining("JWT_KEY")
                .hasStackTraceContaining("32바이트")
                .hasMessageNotContaining(shortKey);
    }

    @Test
    void 서명_키가_32바이트면_기동한다() {
        assertThatCode(() -> init("a".repeat(32))).doesNotThrowAnyException();
    }

    private void init(String key) {
        JwtService jwtService = new JwtService(null, null);
        ReflectionTestUtils.setField(jwtService, "key", key);
        ReflectionTestUtils.invokeMethod(jwtService, "init");
    }
}
