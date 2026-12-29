package com.d208.cs.app.batch.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Slf4j
@Configuration
public class FCMConfig {
    @Value("${firebase.credentials-path:}")
    private String credentialsPath;

    /** 서비스 계정 키가 없으면 null을 반환하여 알림 전송만 비활성화 */
    @Bean
    FirebaseMessaging firebaseMessaging() throws IOException {
        // 키 파일을 지정하지 않으면 docker-compose가 빈 파일(/dev/null)을 연결함
        if (credentialsPath.isBlank() || new File(credentialsPath).length() == 0) {
            log.warn("Firebase 서비스 계정 키가 없어 알림 전송을 비활성화합니다.");
            return null;
        }

        FirebaseApp firebaseApp = null;
        List<FirebaseApp> firebaseAppList = FirebaseApp.getApps();

        if (firebaseAppList != null && !firebaseAppList.isEmpty()) {
            for (FirebaseApp app : firebaseAppList) {
                if (app.getName().equals(FirebaseApp.DEFAULT_APP_NAME)) {
                    firebaseApp = app;
                }
            }
        } else {
            try (InputStream serviceAccount = new FileInputStream(credentialsPath)) {
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .setConnectTimeout(5_000)
                        .setReadTimeout(10_000)
                        .build();

                firebaseApp = FirebaseApp.initializeApp(options);
            }
        }

        return FirebaseMessaging.getInstance(firebaseApp);
    }
}
