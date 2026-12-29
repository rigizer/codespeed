package com.d208.cs.app.api.service.naver;

import com.d208.cs.app.api.dto.response.naver.VoiceResponseDTO;
import com.d208.cs.app.api.service.aws.AWSService;
import com.d208.cs.common.entity.naver.NaverClovaHistory;
import com.d208.cs.common.repository.naver.NaverClovaHistoryRepository;
import com.d208.cs.common.util.network.Header;
import com.d208.cs.common.util.network.Post;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.core5.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Date;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class NaverService {
    private final NaverClovaHistoryRepository naverClovaHistoryRepository;
    private final AWSService awsService;

    @Value("${cloud.naver.clova.api-url}")
    private String API_URL;

    @Value("${cloud.naver.clova.credentials.client-id}")
    private String CLIENT_ID;

    @Value("${cloud.naver.clova.credentials.client-secret}")
    public String CLIENT_SECRET;

    public VoiceResponseDTO clovaVoice(String content) {
        // 기존에 동일한 내용으로 조회된 content가 있는지 확인
        // 있으면 네이버 클로바로부터 요청한 기존의 url을 보내준다
        Optional<NaverClovaHistory> naverClovaHistory = naverClovaHistoryRepository.findByContent(content);
        if (naverClovaHistory.isPresent()) {
            String voiceUrl = naverClovaHistory.get().getName();

            return VoiceResponseDTO.builder()
                    .voiceUrl(voiceUrl)
                    .build();
        }

        File file = voiceRequest(content);
        String voiceUrl = awsService.voiceUpload(file).getVoiceUrl();

        historyLog(content, voiceUrl);

        return VoiceResponseDTO.builder()
                .voiceUrl(voiceUrl)
                .build();
    }

    private File voiceRequest(String content) {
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

            return getFile(post.getResultInputStream());
        } catch (Exception e) {
            throw new RuntimeException("통신 오류");
        }
    }

    private File getFile(InputStream is) {
        try {
            int read = 0;
            byte[] bytes = new byte[1024];

            String randomName = Long.valueOf(new Date().getTime()).toString();
            File f = new File(randomName + ".mp3");
            f.createNewFile();

            OutputStream os = new FileOutputStream(f);
            while ((read = is.read(bytes)) != -1) {
                os.write(bytes, 0, read);
            }

            is.close();
            os.close();

            return f;
        } catch (Exception e) {
            throw new RuntimeException("파일 생성중 오류가 발생했습니다");
        }
    }

    private void historyLog(String content, String name) {
        NaverClovaHistory naverClovaHistory = new NaverClovaHistory();
        naverClovaHistory.setContent(content);
        naverClovaHistory.setName(name);

        naverClovaHistoryRepository.save(naverClovaHistory);
    }
}
