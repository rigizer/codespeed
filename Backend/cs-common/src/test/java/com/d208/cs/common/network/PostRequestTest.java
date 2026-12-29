package com.d208.cs.common.network;

import com.d208.cs.common.util.HTTPUtils;
import com.d208.cs.common.util.JSONUtils;
import com.d208.cs.common.util.URLUtils;
import com.d208.cs.common.util.network.Header;
import com.d208.cs.common.util.network.Post;
import com.d208.cs.common.util.network.RequestBody;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.apache.hc.core5.http.HttpStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 외부 API를 호출하므로 EXTERNAL_API_TEST=true 일 때만 실행
@EnabledIfEnvironmentVariable(named = "EXTERNAL_API_TEST", matches = "true")
public class PostRequestTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final String MODEL = "gpt-3.5-turbo";

    private final String API_KEY = System.getenv("OPENAI_API_KEY");
    private final String content = "안녕";

    @Test
    public void test() {
        String url = "https://api.openai.com/v1/chat/completions";

        Header header = new Header()
                .append("User-Agent", HTTPUtils.USER_AGENT)
                .append("Accept-Language", HTTPUtils.ACCEPT_LANGUAGE)
                .append("Connection", HTTPUtils.CONNECTION)
                .append("Content-Type", HTTPUtils.CONTENT_TYPE_JSON)
                .append("Authorization", String.format("Bearer %s", API_KEY));

        JsonArray jsonArray = new JsonArray();
        JsonObject messages = new JsonObject();
        messages.addProperty("role", "user");
        messages.addProperty("content", content);
        jsonArray.add(messages);

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("model", MODEL);
        jsonObject.add("messages", jsonArray);

        RequestBody requestBody = new RequestBody(jsonObject);

        try {
            Post post = new Post(url)
                    .setHeader(header)
                    .setRequestBody(requestBody)
                    .execute();

            int responseCode = post.getResponseCode();
            if (responseCode != HttpStatus.SC_OK) {
                logger.debug("responseCode: {}", responseCode);
                throw new RuntimeException("통신 오류: " + post.getUrl());
            }

            logger.debug(JSONUtils.parse(post.getResult()).toString());
        } catch(Exception e) {
            e.printStackTrace();
            logger.error("오류가 발생했습니다");
            throw new RuntimeException();
        }
    }
}
