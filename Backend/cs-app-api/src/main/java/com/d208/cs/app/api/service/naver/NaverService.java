package com.d208.cs.app.api.service.naver;

import com.d208.cs.app.api.dto.response.naver.VoiceResponseDTO;
import com.d208.cs.common.entity.naver.NaverClovaHistory;
import com.d208.cs.common.repository.naver.NaverClovaHistoryRepository;
import com.d208.cs.common.util.network.Header;
import com.d208.cs.common.util.network.Post;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class NaverService {
    private final NaverClovaHistoryRepository naverClovaHistoryRepository;

    @Value("${cloud.naver.clova.api-url}")
    private String API_URL;

    @Value("${cloud.naver.clova.credentials.client-id}")
    private String CLIENT_ID;

    @Value("${cloud.naver.clova.credentials.client-secret}")
    public String CLIENT_SECRET;

    public VoiceResponseDTO clovaVoice(String content) {
        try {
            Header header = new Header()
                    .append("X-NCP-APIGW-API-KEY-ID", CLIENT_ID)
                    .append("X-NCP-APIGW-API-KEY", CLIENT_SECRET)
                    .appendParam("speaker", "vara")
                    .appendParam("text", content)
                    .appendParam("volume", "0")
                    .appendParam("speed", "0")
                    .appendParam("pitch", "0");

            Post post = new Post(API_URL)
                    .setHeader(header)
                    .execute();

            if (post.getResponseCode() != HttpStatus.SC_OK) {
                System.out.println(post.getResponseCode());
                System.out.println(post.getReasonPhrase());

                throw new RuntimeException("알 수 없는 통신 오류");
            }
        } catch (Exception e) {
            throw new RuntimeException("통신 오류");
        }

        


        return null;
    }

    private void historyLog(String content, String name) {
        NaverClovaHistory naverClovaHistory = new NaverClovaHistory();
        naverClovaHistory.setContent(content);
        naverClovaHistory.setName(name);

        naverClovaHistoryRepository.save(naverClovaHistory);
    }
}
