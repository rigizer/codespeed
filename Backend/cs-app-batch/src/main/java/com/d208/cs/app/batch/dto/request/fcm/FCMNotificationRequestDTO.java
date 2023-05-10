package com.d208.cs.app.batch.dto.request.fcm;

import com.d208.cs.common.entity.member.Member;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class FCMNotificationRequestDTO {
    private Member member;
    private String title;
    private String body;
//    private String image;
//    private Map<String, String> data;

    @Builder
    public FCMNotificationRequestDTO(Member member, String title, String body) {
        this.member = member;
        this.title = title;
        this.body = body;
//        this.image = image;
//        this.data = data;
    }
}
