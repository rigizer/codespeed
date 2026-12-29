package com.d208.cs.app.api.service.naver;

import com.d208.cs.app.api.dto.response.naver.VoiceResponseDTO;
import com.d208.cs.app.api.service.aws.AWSService;
import com.d208.cs.app.api.service.limit.RateLimiter;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.naver.NaverClovaHistory;
import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.repository.interview.InterviewRepository;
import com.d208.cs.common.repository.naver.NaverClovaHistoryRepository;
import com.d208.cs.common.util.network.Header;
import com.d208.cs.common.util.network.Post;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Duration;
import java.util.Optional;

/** 외부 API를 호출하는 동안 DB 연결을 잡고 있지 않도록 트랜잭션을 걸지 않는다. */
@Service
@RequiredArgsConstructor
public class NaverService {
    private final NaverClovaHistoryRepository naverClovaHistoryRepository;
    private final InterviewRepository interviewRepository;
    private final AWSService awsService;
    private final RateLimiter rateLimiter;

    @Value("${cloud.naver.clova.api-url}")
    private String API_URL;

    @Value("${cloud.naver.clova.credentials.client-id}")
    private String CLIENT_ID;

    @Value("${cloud.naver.clova.credentials.client-secret}")
    private String CLIENT_SECRET;

    @Value("${rate-limit.tts.limit}")
    private int LIMIT;

    @Value("${rate-limit.tts.window}")
    private Duration LIMIT_WINDOW;

    public VoiceResponseDTO clovaVoice(Member member, String content) {
        // 앱은 면접 질문만 음성으로 요청한다
        if (!interviewRepository.existsByTitle(content)) {
            throw new ServiceException(HttpStatus.BAD_REQUEST, "등록된 면접 질문만 음성으로 만들 수 있습니다");
        }

        // 기존에 만든 음성이 있으면 그 주소를 보내준다
        Optional<NaverClovaHistory> naverClovaHistory = naverClovaHistoryRepository.findFirstByContentOrderById(content);
        if (naverClovaHistory.isPresent()) {
            return VoiceResponseDTO.builder()
                    .voiceUrl(naverClovaHistory.get().getName())
                    .build();
        }

        rateLimiter.check("tts", member.getId(), LIMIT, LIMIT_WINDOW);
        VoiceResponseDTO voice = awsService.voiceUpload(voiceRequest(content));
        historyLog(content, voice.getVoiceUrl());
        return voice;
    }

    private byte[] voiceRequest(String content) {
        Header header = new Header()
                .append("X-NCP-APIGW-API-KEY-ID", CLIENT_ID)
                .append("X-NCP-APIGW-API-KEY", CLIENT_SECRET)
                .appendParam("speaker", "vara")
                .appendParam("text", content)
                .appendParam("volume", "0")
                .appendParam("speed", "0")
                .appendParam("pitch", "0");

        try {
            Post post = new Post(API_URL)
                    .setHeader(header)
                    .execute();

            if (post.getResponseCode() != HttpStatus.OK.value()) {
                throw new IOException("CLOVA Voice 응답 코드 " + post.getResponseCode());
            }

            return post.getResultBytes();
        } catch (IOException e) {
            throw new ServiceException("음성을 만들지 못했습니다. 잠시 후 다시 시도해 주세요", e);
        }
    }

    private void historyLog(String content, String name) {
        NaverClovaHistory naverClovaHistory = new NaverClovaHistory();
        naverClovaHistory.setContent(content);
        naverClovaHistory.setName(name);

        naverClovaHistoryRepository.save(naverClovaHistory);
    }
}
