package com.d208.cs.app.batch.scheduler;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class FCMNotificationSchedulerTest {
    private static final int ACTIVE_MEMBERS = 40;

    @Autowired
    FCMNotificationScheduler scheduler;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    RequestMappingHandlerMapping requestMappingHandlerMapping;
    @MockitoBean
    FirebaseMessaging firebaseMessaging;

    private final Set<Object> tokens = ConcurrentHashMap.newKeySet();
    private final AtomicInteger running = new AtomicInteger();
    private final AtomicInteger maxRunning = new AtomicInteger();

    @BeforeEach
    void setUp() throws FirebaseMessagingException {
        jdbc.update("UPDATE member SET fcm_token = NULL");
        for (int i = 0; i < ACTIVE_MEMBERS; i++) {
            insert("active" + i, false, "token-" + i);
        }
        insert("left", true, "token-left");
        insert("blank", false, " ");
        when(firebaseMessaging.send(any())).thenAnswer(invocation -> {
            maxRunning.accumulateAndGet(running.incrementAndGet(), Math::max);
            tokens.add(ReflectionTestUtils.getField(invocation.getArgument(0, Message.class), "token"));
            Thread.sleep(50);
            running.decrementAndGet();
            return "ok";
        });
    }

    @Test
    void 탈퇴하지_않은_회원에게만_제한된_스레드로_보낸다(CapturedOutput output) throws Exception {
        scheduler.notiAt9pm();

        verify(firebaseMessaging, after(1500).times(ACTIVE_MEMBERS)).send(any());
        assertThat(tokens).hasSize(ACTIVE_MEMBERS).doesNotContain("token-left");
        assertThat(maxRunning.get()).isLessThanOrEqualTo(8);
        assertThat(output).doesNotContain("active1@example.com");
    }

    @Test
    void 알림을_보내는_HTTP_주소가_없다() {
        assertThat(requestMappingHandlerMapping.getHandlerMethods().keySet())
                .noneMatch(mapping -> mapping.toString().contains("/fcm"));
    }

    private void insert(String name, boolean isLeave, String token) {
        jdbc.update("DELETE FROM member WHERE nickname = ?", name);
        jdbc.update("""
                INSERT INTO member (email, provider, role, nickname, fcm_token, level, exp, is_leave)
                VALUES (?, 'KAKAO', 'ROLE_USER', ?, ?, 1, 0, ?)""", name + "@example.com", name, token, isLeave);
    }
}
