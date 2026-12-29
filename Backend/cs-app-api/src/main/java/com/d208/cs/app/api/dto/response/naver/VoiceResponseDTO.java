package com.d208.cs.app.api.dto.response.naver;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VoiceResponseDTO {
    @Schema(description = "MP3 파일 주소", example = "https://example.com/audio/sample.mp3", requiredMode = Schema.RequiredMode.REQUIRED)
    private String voiceUrl;

    @Builder
    public VoiceResponseDTO(String voiceUrl) {
        this.voiceUrl = voiceUrl;
    }
}
