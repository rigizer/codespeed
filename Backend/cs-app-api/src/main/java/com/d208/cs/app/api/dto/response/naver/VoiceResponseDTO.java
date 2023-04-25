package com.d208.cs.app.api.dto.response.naver;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VoiceResponseDTO {
    private String voiceUrl;

    @Builder
    public VoiceResponseDTO(String voiceUrl) {
        this.voiceUrl = voiceUrl;
    }
}
