package com.d208.cs.common.network;

import com.d208.cs.common.util.network.Post;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.SocketTimeoutException;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

class TimeoutTest {

    @Test
    void 외부_서버가_응답하지_않으면_기다리기를_멈춘다() throws Exception {
        // 연결은 되지만 응답하지 않는 서버
        try (ServerSocket server = new ServerSocket(0, 10, InetAddress.getLoopbackAddress())) {
            String url = "http://127.0.0.1:" + server.getLocalPort();

            assertTimeoutPreemptively(Duration.ofSeconds(25), () -> {
                assertThrows(SocketTimeoutException.class, () -> new Post(url).execute());
            });
        }
    }
}
