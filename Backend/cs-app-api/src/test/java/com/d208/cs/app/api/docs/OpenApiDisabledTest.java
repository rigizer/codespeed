package com.d208.cs.app.api.docs;

import com.d208.cs.app.api.support.ApiTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OpenApiDisabledTest extends ApiTest {

    @ParameterizedTest
    @ValueSource(strings = {"/v3/api-docs", "/v3/api-docs/swagger-config", "/swagger-ui/index.html"})
    void 켜지_않으면_문서를_볼_수_없다(String path) throws Exception {
        mvc.perform(request(HttpMethod.GET, path, null)).andExpect(status().isNotFound());
    }
}
