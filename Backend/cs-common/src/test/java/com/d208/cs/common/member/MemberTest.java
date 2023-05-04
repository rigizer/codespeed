package com.d208.cs.common.member;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.type.Provider;
import com.d208.cs.common.type.Role;
import com.d208.cs.common.util.member.MemberUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class MemberTest {

    private final int QUIZ_EXP = 5;
    @Autowired
    MemberRepository memberRepository;

    @Test
    public void expIncreaseTest() {

        // given
        int correctCnt = 20;
        Member member = getMember();

        // when
        MemberUtils.setIncreasedExp(member, correctCnt * QUIZ_EXP);

        // then
        Assertions.assertEquals(2, member.getLevel());
        Assertions.assertEquals(0, member.getExp());

        // when
        MemberUtils.setIncreasedExp(member, correctCnt * QUIZ_EXP);

        // then
        Assertions.assertEquals(2, member.getLevel());
        Assertions.assertEquals(100, member.getExp());

        // when (Level4 -> 5)
        member.setLevel(4);
        member.setExp(385);

        MemberUtils.setIncreasedExp(member, 4 * QUIZ_EXP);

        // then
        Assertions.assertEquals(5, member.getLevel());
        Assertions.assertEquals(0, member.getExp());
    }

    private Member getMember() {
        return Member.builder()
                .email("test@kakao.com")
                .fcmToken("")
                .role(Role.ROLE_USER)
                .nickname("test")
                .provider(Provider.KAKAO)
                .profileImg("")
                .build();
    }
}
