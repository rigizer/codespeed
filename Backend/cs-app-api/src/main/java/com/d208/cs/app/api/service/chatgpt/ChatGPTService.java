package com.d208.cs.app.api.service.chatgpt;

import com.d208.cs.common.entity.chatgpt.ChatGPTHistory;
import com.d208.cs.common.repository.chatgpt.ChatGPTHistoryRepository;
import com.d208.cs.common.util.HTTPUtils;
import com.d208.cs.common.util.JSONUtils;
import com.d208.cs.common.util.network.Header;
import com.d208.cs.common.util.network.Post;
import com.d208.cs.common.util.network.RequestBody;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.core5.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ChatGPTService {
    @Value("${openai.chatgpt.api-url}")
    private String API_URL;

    @Value("${openai.chatgpt.api-key}")
    private String API_KEY;

    @Value("${openai.chatgpt.model}")
    private String MODEL;

    private final ChatGPTHistoryRepository chatGPTHistoryRepository;

    public String chatgpt(String content) {
        // 기존에 동일한 내용으로 조회된 content가 있는지 확인
        // 있으면 ChatGPT로부터 요청한 기존의 답변을 보내준다
        Optional<ChatGPTHistory> chatGPTHistory = chatGPTHistoryRepository.findByContent(content);
        if (chatGPTHistory.isPresent()) {
            return chatGPTHistory.get().getMessage();
        }

        JsonObject request = request(content);
        String message = parse(content, request);

        return message;
    }

    private void historyLog(String content, String message, int promptTokens, int completionTokens, int totalTokens) {
        ChatGPTHistory chatGPTHistory = new ChatGPTHistory();
        chatGPTHistory.setContent(content);
        chatGPTHistory.setMessage(message);
        chatGPTHistory.setPromptTokens(promptTokens);
        chatGPTHistory.setCompletionTokens(completionTokens);
        chatGPTHistory.setTotalTokens(totalTokens);

        chatGPTHistoryRepository.save(chatGPTHistory);
    }

    private JsonObject request(String content) {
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
            Post post = new Post(API_URL)
                    .setHeader(header)
                    .setRequestBody(requestBody)
                    .execute();

            int responseCode = post.getResponseCode();
            if (responseCode != HttpStatus.SC_OK) {
                log.debug("responseCode: {}", responseCode);
                throw new RuntimeException("통신 오류: " + post.getUrl());
            }

            return JSONUtils.parse(post.getResult());
        } catch(Exception e) {
            e.printStackTrace();
            log.error("오류가 발생했습니다");
            throw new RuntimeException();
        }
    }

    private String parse(String content, JsonObject request) {
        String message = request
                .getAsJsonArray("choices")
                .get(0)
                .getAsJsonObject()
                .get("message")
                .getAsJsonObject()
                .get("content")
                .getAsString();

        int promptTokens = request
                .getAsJsonObject("usage")
                .get("prompt_tokens")
                .getAsInt();

        int completionTokens = request
                .getAsJsonObject("usage")
                .get("completion_tokens")
                .getAsInt();

        int totalTokens = request
                .getAsJsonObject("usage")
                .get("total_tokens")
                .getAsInt();

        historyLog(content, message, promptTokens, completionTokens, totalTokens);

        return message;
    }
}
