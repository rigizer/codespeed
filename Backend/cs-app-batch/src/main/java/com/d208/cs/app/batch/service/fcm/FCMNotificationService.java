package com.d208.cs.app.batch.service.fcm;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.repository.member.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class FCMNotificationService {
    private final ObjectProvider<FirebaseMessaging> firebaseMessagingProvider;
    private final MemberRepository memberRepository;

    @Value("${firebase.send-threads:8}")
    private int sendThreads;

    /** 탈퇴하지 않은 회원 모두에게 보내고, 발송이 끝날 때까지 기다린다. */
    public void sendToAllMembers(String title, String body) {
        FirebaseMessaging firebaseMessaging = firebaseMessagingProvider.getIfAvailable();
        if (firebaseMessaging == null) {
            log.warn("Firebase 서비스 계정 키가 설정되지 않아 알림을 보내지 않습니다.");
            return;
        }

        Notification notification = Notification.builder()
                .setTitle(title)
                .setBody(body)
                .build();
        List<Member> members = memberRepository.findAllNotificationTargets();
        AtomicInteger failed = new AtomicInteger();

        try (ExecutorService executor = Executors.newFixedThreadPool(sendThreads)) {
            members.forEach(member -> executor.submit(() -> {
                try {
                    firebaseMessaging.send(Message.builder()
                            .setToken(member.getFcmToken())
                            .setNotification(notification)
                            .build());
                } catch (FirebaseMessagingException | RuntimeException e) {
                    failed.incrementAndGet();
                    log.warn("알림 전송 실패. memberId={}, 원인={}", member.getId(), e.getMessage());
                }
            }));
        }

        log.info("알림 전송 결과. 대상={}, 실패={}", members.size(), failed.get());
    }
}
