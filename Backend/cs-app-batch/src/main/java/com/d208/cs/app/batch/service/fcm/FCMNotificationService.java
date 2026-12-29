package com.d208.cs.app.batch.service.fcm;

import com.d208.cs.app.batch.dto.request.fcm.FCMNotificationRequestDTO;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.util.StringUtils;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Slf4j
@Service
@RequiredArgsConstructor
public class FCMNotificationService {
    private final ObjectProvider<FirebaseMessaging> firebaseMessagingProvider;
    private final MemberRepository memberRepository;

    public void sendAllNotificationByToken(String title, String body) {
        log.info("커스텀 알림 전송 시작");

        memberRepository.findAll().forEach(member -> {
            log.info("[Message Send] {} / {}", member.getEmail(), member.getNickname());

            new Thread(new Runnable() {
                private Member member;

                public Runnable init(Member member) {
                    this.member = member;
                    return this;
                }

                @Override
                public void run() {
                    try {
                        sendNotificationByToken(
                            FCMNotificationRequestDTO.builder()
                                .member(member)
                                .title(title)
                                .body(body)
                                .build()
                        );
                    } catch (RuntimeException e){
                        log.error(e.getMessage());
                    }
                }
            }.init(member)).start();
        });

        log.info("커스텀 알림 전송 종료");
    }

    public String sendNotificationByToken(FCMNotificationRequestDTO requestDTO) {
        FirebaseMessaging firebaseMessaging = firebaseMessagingProvider.getIfAvailable();
        if (firebaseMessaging == null) {
            throw new IllegalStateException("Firebase 서비스 계정 키가 설정되지 않아 알림을 보낼 수 없습니다.");
        }

        Member member = memberRepository.findById(requestDTO.getMember().getId()).orElseThrow(() -> {
            throw new NoSuchElementException("해당 유저가 존재하지 않습니다.");
        });

        if (StringUtils.isNotNullOrEmpty(member.getFcmToken().trim())) {
            Notification notification = Notification.builder()
                    .setTitle(requestDTO.getTitle())
                    .setBody(requestDTO.getBody())
//                    .setImage(requestDTO.getImage())
                    .build();

            Message message = Message.builder()
                    .setToken(member.getFcmToken())
                    .setNotification(notification)
//                    .putAllData(requestDTO.getData())
                    .build();

            try {
                firebaseMessaging.send(message);
                return "알림을 성공적으로 전송했습니다. targetUserId=" + requestDTO.getMember().getId();
            } catch (FirebaseMessagingException e) {
                e.printStackTrace();
                throw new RuntimeException("알림 보내기를 실패하였습니다. targetUserId=" + requestDTO.getMember().getId());
            }
        } else {
            throw new NoSuchElementException("서버에 저장된 해당 유저의 FirebaseToken이 존재하지 않습니다. targetUserId=" + requestDTO.getMember().getId());
        }
    }
}
