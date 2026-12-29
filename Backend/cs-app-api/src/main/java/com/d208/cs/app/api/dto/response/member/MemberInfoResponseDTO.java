package com.d208.cs.app.api.dto.response.member;

import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(description = "닉네임", example = "코드스피드", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nickname;
    @Schema(description = "프로필 이미지 주소", example = "https://example.com/image/profile.png", types = {"string", "null"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private String profileImg;
    @Schema(description = "레벨 (1~5)", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer level;
    @Schema(description = "다음 레벨. 최고 레벨이면 지금 레벨과 같음", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer nextLevel;
    @Schema(description = "현재 레벨에서 모은 경험치", example = "35", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer exp;
    @Schema(description = "다음 레벨까지 남은 경험치. 최고 레벨이면 maxExp와 같음", example = "165", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer expRemainingNextLevel;
    @Schema(description = "가입한 소셜 계정", example = "KAKAO", requiredMode = Schema.RequiredMode.REQUIRED)
    private Provider provider;
    @Schema(description = "이메일", example = "user@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;
    @Schema(description = "탈퇴 여부", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isLeft;
    @Schema(description = "현재 레벨에 필요한 전체 경험치", example = "200", requiredMode = Schema.RequiredMode.REQUIRED)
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
