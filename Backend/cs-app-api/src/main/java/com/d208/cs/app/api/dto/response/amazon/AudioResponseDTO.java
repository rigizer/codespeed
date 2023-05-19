package com.d208.cs.app.api.dto.response.amazon;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AudioResponseDTO {
    private String audioUrl;

    @Builder
    public AudioResponseDTO(String audioUrl) {
        this.audioUrl = audioUrl;
    }
}
