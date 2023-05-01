package com.d208.cs.app.api.dto.response.question;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuestionResponseDTO {
    private int id;
    private int memberId;
    private String memberNickname;
    private int categoryId;
    private String title;
    private boolean isDeleted;
    private int likeCnt;
    private boolean isLike;
    private int bookmarkCnt;
    private boolean isBookmark;

    @Builder
    public QuestionResponseDTO(int id, int memberId, String memberNickname, int categoryId, String title, boolean isDeleted, int likeCnt, boolean isLike, int bookmarkCnt, boolean isBookmark) {
        this.id = id;
        this.memberId = memberId;
        this.memberNickname = memberNickname;
        this.categoryId = categoryId;
        this.title = title;
        this.isDeleted = isDeleted;
        this.likeCnt = likeCnt;
        this.isLike = isLike;
        this.bookmarkCnt = bookmarkCnt;
        this.isBookmark = isBookmark;
    }
}
