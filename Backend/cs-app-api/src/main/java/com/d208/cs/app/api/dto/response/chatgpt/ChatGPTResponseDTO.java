package com.d208.cs.app.api.dto.response.chatgpt;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatGPTResponseDTO {
    private String comment;

    @Builder
    public ChatGPTResponseDTO(String comment) {
        this.comment = comment;
    }
}
