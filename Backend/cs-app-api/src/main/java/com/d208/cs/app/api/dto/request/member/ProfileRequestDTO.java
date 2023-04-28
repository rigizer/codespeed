package com.d208.cs.app.api.dto.request.member;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProfileRequestDTO {
    @Schema(
            description = "닉네임",
            required = true,
            type = "String"
    )
    private String nickname;

    @Schema(

            description = "업로드할 이미지 파일(max-file-size: 10MB / max-request-size: 10MB)",
            required = true,
            type = "png/ jpeg 등 이미지 MultipartFile"
    )
    private MultipartFile profileImg;

    @Builder
    public ProfileRequestDTO(String nickname, MultipartFile profileImg) {
        this.nickname = nickname;
        this.profileImg = profileImg;
    }
}
