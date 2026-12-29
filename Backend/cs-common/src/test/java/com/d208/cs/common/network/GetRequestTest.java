package com.d208.cs.common.network;

import com.d208.cs.common.util.HTTPUtils;
import com.d208.cs.common.util.network.Get;
import com.d208.cs.common.util.network.Header;
import org.apache.hc.core5.http.HttpStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 외부 API를 호출하므로 EXTERNAL_API_TEST=true 일 때만 실행
@EnabledIfEnvironmentVariable(named = "EXTERNAL_API_TEST", matches = "true")
public class GetRequestTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Test
    public void test() {
        String url = "https://jsonplaceholder.typicode.com/posts/1";

        Header header = new Header()
                .append("User-Agent", HTTPUtils.USER_AGENT)
                .append("Accept-Language", HTTPUtils.ACCEPT_LANGUAGE)
                .append("Connection", HTTPUtils.CONNECTION);

        try {
            Get get = new Get(url)
                    .setHeader(header)
                    .execute();

            int responseCode = get.getResponseCode();
            if (responseCode != HttpStatus.SC_OK) {
                logger.debug("responseCode: {}", responseCode);
                throw new RuntimeException("통신 오류: " + get.getUrl());
            }

            logger.debug(get.getResult());
        } catch(Exception e) {
            e.printStackTrace();
            logger.error("오류가 발생했습니다");
            throw new RuntimeException();
        }
    }
}
