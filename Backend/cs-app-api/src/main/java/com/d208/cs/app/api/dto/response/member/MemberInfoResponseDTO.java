package com.d208.cs.app.api.dto.response.member;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.type.Provider;
import com.d208.cs.common.util.member.MemberUtils;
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
    private Integer nextLevel;
    private Integer exp;
    private Integer expRemainingNextLevel;
    private Provider provider;
    private String email;
    private Boolean isLeft;
    private Integer maxExp;

    @Builder
    public MemberInfoResponseDTO(Member member) {
        this.nickname = member.getNickname();
        this.profileImg = member.getProfileImg();
        this.level = member.getLevel();
        this.nextLevel = member.getLevel() == MemberUtils.MAX_LEVEL ? member.getLevel() : member.getLevel() + 1;
        this.exp = member.getExp();
        this.provider = member.getProvider();
        this.email = member.getEmail();
        this.isLeft = member.isLeave();
        this.expRemainingNextLevel =
                member.getLevel() >= MemberUtils.MAX_LEVEL ? this.level * MemberUtils.MULTIPLIER
                : member.getLevel() * MemberUtils.MULTIPLIER - member.getExp();
        this.maxExp = this.level * MemberUtils.MULTIPLIER;
    }
}
