package com.d208.cs.common.naver;

import com.d208.cs.common.util.network.Header;
import com.d208.cs.common.util.network.Post;
import org.apache.hc.core5.http.HttpStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Date;

// 외부 API를 호출하므로 EXTERNAL_API_TEST=true 일 때만 실행
@EnabledIfEnvironmentVariable(named = "EXTERNAL_API_TEST", matches = "true")
public class NaverCloudPlatformTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static String API_URL = "https://naveropenapi.apigw.ntruss.com/tts-premium/v1/tts";
    private static String CLIENT_ID = System.getenv("NAVER_CLOVA_CLIENT_ID");
    public static String CLIENT_SECRET = System.getenv("NAVER_CLOVA_CLIENT_SECRET");

    @Test
    public void tts() {
        try {
            String text = "테스트";

            Header header = new Header()
                    .append("X-NCP-APIGW-API-KEY-ID", CLIENT_ID)
                    .append("X-NCP-APIGW-API-KEY", CLIENT_SECRET)
                    .appendParam("speaker", "vara")
                    .appendParam("text", text)
                    .appendParam("volume", "0")
                    .appendParam("speed", "0")
                    .appendParam("pitch", "0");

            Post post = new Post(API_URL)
                    .setHeader(header)
                    .execute();

            if (post.getResponseCode() != HttpStatus.SC_OK) {
                System.out.println(post.getResponseCode());
                System.out.println(post.getReasonPhrase());

                throw new RuntimeException("통신 오류: " + post.getUrl());
            }

            InputStream is = new ByteArrayInputStream(post.getResultBytes());
            int read = 0;
            byte[] bytes = new byte[1024];

            String randomName = Long.valueOf(new Date().getTime()).toString();
            File f = new File(randomName + ".mp3");
            f.createNewFile();

            OutputStream outputStream = new FileOutputStream(f);
            while ((read = is.read(bytes)) != -1) {
                outputStream.write(bytes, 0, read);
            }

            is.close();
            outputStream.close();

            f.delete();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
