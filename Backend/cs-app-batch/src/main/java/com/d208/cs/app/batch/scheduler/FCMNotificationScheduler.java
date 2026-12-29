package com.d208.cs.app.batch.scheduler;


import com.d208.cs.app.batch.service.fcm.FCMNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.task.ThreadPoolTaskSchedulerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class FCMNotificationScheduler {
    private final FCMNotificationService fcmNotificationService;

    @Bean
    public ThreadPoolTaskScheduler taskScheduler(ThreadPoolTaskSchedulerBuilder builder) {
        return builder.build();
    }

    @Scheduled(cron = "0 0 21 * 1/1 ?")
    public void notiAt9pm() {
        log.info("오후 9시 정기 알림 전송 시작");
        fcmNotificationService.sendToAllMembers("오늘도 CS공부 하셨나요?", "OX 퀴즈 문제 풀어보며, 함께 공부해봐요!");
        log.info("오후 9시 정기 알림 전송 종료");
    }
}
