package com.d208.cs.app.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.services.s3.S3Client;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AWSS3ConfigTest {

    // DB에 저장된 기존 파일 주소와 같은 형식이어야 한다. 키가 없어도 클라이언트는 생성되어야 한다.
    @Test
    void 파일_주소_형식_유지() {
        AWSS3Config config = new AWSS3Config();
        ReflectionTestUtils.setField(config, "ACCESS_KEY", "");
        ReflectionTestUtils.setField(config, "SECRET_KEY", "");
        ReflectionTestUtils.setField(config, "REGION", "ap-northeast-2");

        try (S3Client s3Client = config.s3Client()) {
            String url = s3Client.utilities()
                    .getUrl(request -> request.bucket("test-bucket").key("image/a_b.png"))
                    .toString();

            assertEquals("https://test-bucket.s3.ap-northeast-2.amazonaws.com/image/a_b.png", url);
        }
    }
}
