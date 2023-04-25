package com.d208.cs.app.api.dto.response.amazon;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ImageResponseDTO {
    private String imageUrl;

    @Builder
    public ImageResponseDTO(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
