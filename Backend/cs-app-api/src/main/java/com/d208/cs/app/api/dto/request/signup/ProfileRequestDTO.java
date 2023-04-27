package com.d208.cs.app.api.dto.request.signup;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

@Getter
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
        MultipartFile emptyFile = new MultipartFile() {
            @Override
            public String getName() {
                return null;
            }

            @Override
            public String getOriginalFilename() {
                return null;
            }

            @Override
            public String getContentType() {
                return null;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public long getSize() {
                return 0;
            }

            @Override
            public byte[] getBytes() throws IOException {
                return new byte[0];
            }

            @Override
            public InputStream getInputStream() throws IOException {
                return null;
            }

            @Override
            public void transferTo(File dest) throws IOException, IllegalStateException {

            }
        };
        this.profileImg = !Objects.isNull(profileImg) ? profileImg : emptyFile;
    }
}
