package com.d208.cs.app.api.dto;


import lombok.*;

@ToString
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BaseResponseDTO {

    private int statusCode;
    private String statusMessage;
    private String statusName;
    private final Long timestamp = System.currentTimeMillis();

    public BaseResponseDTO(int statusCode, String statusMessage, String statusName) {
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
        this.statusName = statusName;
    }
}
