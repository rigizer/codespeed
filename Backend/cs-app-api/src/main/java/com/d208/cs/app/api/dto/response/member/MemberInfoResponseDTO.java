package com.d208.cs.app.api.dto.response.member;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.type.Provider;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberInfoResponseDTO {

    private String nickname;
    private String profileImg;
    private Integer level;
    private Integer exp;
    private Provider provider;
    private String email;
    private Boolean isLeft;

    @Builder
    public MemberInfoResponseDTO(Member member) {
        this.nickname = member.getNickname();
        this.profileImg = member.getProfileImg();
        this.level = member.getLevel();
        this.exp = member.getExp();
        this.provider = member.getProvider();
        this.email = member.getEmail();
        this.isLeft = member.isLeave();
    }
}
