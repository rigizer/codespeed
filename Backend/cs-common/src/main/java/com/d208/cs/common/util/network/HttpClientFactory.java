package com.d208.cs.common.util.network;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.Timeout;

/** 외부 API가 응답하지 않아도 요청이 끝없이 기다리지 않도록 제한 시간을 둔다. */
final class HttpClientFactory {
    private static final Timeout CONNECT_TIMEOUT = Timeout.ofSeconds(3);
    // 앱은 60초를 기다리고, 면접 채점은 한 요청에서 외부 API를 최대 세 번 호출한다
    private static final Timeout RESPONSE_TIMEOUT = Timeout.ofSeconds(15);

    private HttpClientFactory() {
    }

    static CloseableHttpClient create() {
        return HttpClients.custom()
                .setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
                        .setDefaultConnectionConfig(ConnectionConfig.custom()
                                .setConnectTimeout(CONNECT_TIMEOUT)
                                .setSocketTimeout(RESPONSE_TIMEOUT)
                                .build())
                        .build())
                .setDefaultRequestConfig(RequestConfig.custom().setResponseTimeout(RESPONSE_TIMEOUT).build())
                .disableAutomaticRetries()
                .build();
    }
}
