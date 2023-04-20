package com.d208.cs.app.api.service.chatgpt;

import com.d208.cs.common.util.HTTPUtils;
import com.d208.cs.common.util.JSONUtils;
import com.d208.cs.common.util.URLUtils;
import com.d208.cs.common.util.network.Header;
import com.d208.cs.common.util.network.Post;
import com.d208.cs.common.util.network.RequestBody;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ChatGPTService {
    private static String API_URL = "https://api.openai.com/v1/chat/completions";
    private static String API_KEY = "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";
    private static String MODEL = "gpt-3.5-turbo";

    public String chatgpt(String text) {
        Header header = new Header()
                .append("User-Agent", HTTPUtils.USER_AGENT)
                .append("Accept-Language", HTTPUtils.ACCEPT_LANGUAGE)
                .append("Connection", HTTPUtils.CONNECTION)
                .append("Content-Type", HTTPUtils.CONTENT_TYPE_JSON)
                .append("Authorization", String.format("Bearer %s", API_KEY));

        JsonArray jsonArray = new JsonArray();
        JsonObject messages = new JsonObject();
        messages.addProperty("role", "user");
        messages.addProperty("content", text);
        jsonArray.add(messages);

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("model", MODEL);
        jsonObject.add("messages", jsonArray);

        RequestBody requestBody = new RequestBody(jsonObject);

        try {
            Post post = new Post(API_URL)
                    .setHeader(header)
                    .setRequestBody(requestBody)
                    .execute();

            int responseCode = post.getResponseCode();
            if (responseCode != HttpStatus.SC_OK) {
                log.debug("responseCode: {}", responseCode);
                throw new RuntimeException("통신 오류: " + post.getUrl());
            }

            return parse(JSONUtils.parse(post.getResult()));
        } catch(Exception e) {
            e.printStackTrace();
            log.error("오류가 발생했습니다");
            throw new RuntimeException();
        }
    }

    private String parse(JsonObject jsonObject) {
        return jsonObject
                .getAsJsonArray("choices")
                .get(0)
                .getAsJsonObject()
                .get("message")
                .getAsJsonObject()
                .get("content")
                .getAsString();
    }
}
