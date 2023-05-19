package com.d208.cs.app.batch.controller.fcm;

import com.d208.cs.app.batch.dto.request.fcm.FCMNotificationRequestDTO;
import com.d208.cs.app.batch.service.fcm.FCMNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/fcm")
@RequiredArgsConstructor
@Tag(name = "FCM", description = "Firebase Cloud Messaging")
public class FCMNotificationAPIController {
    private final FCMNotificationService fcmNotificationService;

    @Operation(summary = "커스텀 전체 알림 보내기")
    @PostMapping("/sendAllNoti")
    public String sendAllNotificationByToken(@RequestBody FCMNotificationRequestDTO requestDTO) {
        fcmNotificationService.sendAllNotificationByToken(requestDTO.getTitle(), requestDTO.getBody());
        return "success";
    }

    @Operation(summary = "커스텀 개별 알림 보내기")
    @PostMapping("/sendNoti")
    public String sendNotificationByToken(@RequestBody FCMNotificationRequestDTO requestDTO) {
        return fcmNotificationService.sendNotificationByToken(requestDTO);
    }
}
