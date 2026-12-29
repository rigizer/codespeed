package com.d208.cs.app.api.dto.response.question;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AnswerResponseDTO {
    @Schema(description = "답변 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int id;
    @Getter(onMethod_ = @Schema(description = "내가 쓴 답변인지 여부", example = "false", requiredMode = Schema.RequiredMode.REQUIRED))
    private boolean isWriter;
    @Schema(description = "작성자 닉네임", example = "코드스피드", requiredMode = Schema.RequiredMode.REQUIRED)
    private String memberNickname;
    @Schema(description = "작성자 프로필 이미지 주소", example = "https://example.com/image/profile.png", types = {"string", "null"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String profileImg;
    @Schema(description = "질문 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int questionId;
    @Schema(description = "답변 내용", example = "스레드는 프로세스의 메모리를 공유합니다.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;
    @Getter(onMethod_ = @Schema(description = "삭제 여부", example = "false", requiredMode = Schema.RequiredMode.REQUIRED))
    private boolean isDeleted;
    @Schema(description = "좋아요 수", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
    private int likeCnt;
    @Getter(onMethod_ = @Schema(description = "내가 좋아요를 눌렀는지 여부", example = "true", requiredMode = Schema.RequiredMode.REQUIRED))
    private boolean isLike;

    @Builder
    public AnswerResponseDTO(int id, boolean isWriter, String memberNickname, String profileImg, int questionId, String content, boolean isDeleted, int likeCnt, boolean isLike) {
        this.id = id;
        this.isWriter = isWriter;
        this.memberNickname = memberNickname;
        this.profileImg = profileImg;
        this.questionId = questionId;
        this.content = content;
        this.isDeleted = isDeleted;
        this.likeCnt = likeCnt;
        this.isLike = isLike;
    }
}
