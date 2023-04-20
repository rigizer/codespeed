package com.d208.cs.common.naver;

import com.d208.cs.common.util.network.Header;
import com.d208.cs.common.util.network.Post;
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
                    .append("Host", "naveropenapi.apigw.ntruss.com")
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

            System.out.println(post.getResponseCode());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
