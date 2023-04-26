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

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Date;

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

    public File clovaVoice(String content) {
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

            File file = getFile(post.getResultInputStream());
            historyLog(content, file.getName());

            return file;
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
