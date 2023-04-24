package com.d208.cs.app.api.dto;

import lombok.*;

@ToString
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DataResponseDTO<T> extends BaseResponseDTO {
    private T data;

    @Builder
    public DataResponseDTO(int statusCode, String statusMessage, String statusName, T data) {
        super(statusCode, statusMessage, statusName);
        this.data = data;
    }
}
