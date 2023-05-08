package com.d208.cs.app.api.dto.response.csstudy;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CSStudyResponseDTO {
    private String title;
    private String content;

    @Builder
    public CSStudyResponseDTO(String title, String content) {
        this.title = title;
        this.content = content;
    }
}
