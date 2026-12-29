package com.d208.cs.app.api.dto.response.question;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuestionResponseDTO {
    @Schema(description = "질문 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int id;
    @Getter(onMethod_ = @Schema(description = "내가 쓴 글인지 여부", example = "false", requiredMode = Schema.RequiredMode.REQUIRED))
    private boolean isWriter;
    @Schema(description = "작성자 닉네임", example = "코드스피드", requiredMode = Schema.RequiredMode.REQUIRED)
    private String memberNickname;
    @Schema(description = "작성자 프로필 이미지 주소", example = "https://example.com/image/profile.png", types = {"string", "null"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String profileImg;
    @Schema(description = "카테고리 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int categoryId;
    @Schema(description = "질문 내용", example = "프로세스와 스레드의 차이는 무엇인가요?", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;
    @Getter(onMethod_ = @Schema(description = "삭제 여부", example = "false", requiredMode = Schema.RequiredMode.REQUIRED))
    private boolean isDeleted;
    @Schema(description = "좋아요 수", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
    private int likeCnt;
    @Getter(onMethod_ = @Schema(description = "내가 좋아요를 눌렀는지 여부", example = "true", requiredMode = Schema.RequiredMode.REQUIRED))
    private boolean isLike;
    @Schema(description = "북마크 수", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private int bookmarkCnt;
    @Getter(onMethod_ = @Schema(description = "내가 북마크했는지 여부", example = "false", requiredMode = Schema.RequiredMode.REQUIRED))
    private boolean isBookmark;
    @Schema(description = "답변 수", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private int answerCnt;

    @Builder
    public QuestionResponseDTO(int id, boolean isWriter, String memberNickname, String profileImg, int categoryId, String title, boolean isDeleted, int likeCnt, boolean isLike, int bookmarkCnt, boolean isBookmark, int answerCnt) {
        this.id = id;
        this.isWriter = isWriter;
        this.memberNickname = memberNickname;
        this.profileImg = profileImg;
        this.categoryId = categoryId;
        this.title = title;
        this.isDeleted = isDeleted;
        this.likeCnt = likeCnt;
        this.isLike = isLike;
        this.bookmarkCnt = bookmarkCnt;
        this.isBookmark = isBookmark;
        this.answerCnt = answerCnt;
    }
}
