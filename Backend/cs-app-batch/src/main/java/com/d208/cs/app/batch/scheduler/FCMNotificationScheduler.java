package com.d208.cs.app.batch.scheduler;


import com.d208.cs.app.batch.dto.request.fcm.FCMNotificationRequestDTO;
import com.d208.cs.app.batch.service.fcm.FCMNotificationService;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.repository.member.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.task.ThreadPoolTaskSchedulerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class FCMNotificationScheduler {
    private final FCMNotificationService fcmNotificationService;
    private final MemberRepository memberRepository;

    @Bean
    public ThreadPoolTaskScheduler taskScheduler(ThreadPoolTaskSchedulerBuilder builder) {
        return builder.build();
    }

    @Scheduled(cron = "0 0 21 * 1/1 ?")
    public void notiAt9pm() {
        String title = "오늘도 CS공부 하셨나요?";
        String body = "OX 퀴즈 문제 풀어보며, 함께 공부해봐요!";

        log.info("오후 9시 정기 알림 전송 시작");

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
                        fcmNotificationService.sendNotificationByToken(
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

        log.info("오후 9시 정기 알림 전송 종료");
    }
}
