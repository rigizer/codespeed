package com.d208.cs.app.api.dto.response.question;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuestionResponseDTO {
    private int id;
    private boolean isWriter;
    private String memberNickname;
    private String profileImg;
    private int categoryId;
    private String title;
    private boolean isDeleted;
    private int likeCnt;
    private boolean isLike;
    private int bookmarkCnt;
    private boolean isBookmark;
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
