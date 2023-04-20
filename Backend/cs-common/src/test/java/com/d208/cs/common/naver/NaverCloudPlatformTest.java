package com.d208.cs.common.naver;

import com.d208.cs.common.util.URLUtils;
import com.d208.cs.common.util.network.Header;
import com.d208.cs.common.util.network.Post;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NaverCloudPlatformTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static String API_URL = "https://naveropenapi.apigw.ntruss.com/tts-premium/v1/tts";
    private static String CLIENT_ID = "g2qn6s5pja";
    public static String CLIENT_SECRET = "klqbFd1xE2xmX9MYObqUFtqNKHkV7kEDWMojtMUF";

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

            System.out.println(post.getReasonPhrase());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
