package com.d208.cs.common.repository.member;

import com.d208.cs.common.config.QuerydslConfiguration;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.type.Provider;
import com.d208.cs.common.type.Role;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Import(QuerydslConfiguration.class)
@EnableJpaRepositories(basePackages = "com.d208.cs.common.repository")
public class MemberRepositoryTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private MemberRepository memberRepository;

    @Test
    public void test() {
        Member member = new Member();
        member.setEmail("tester2@example.com");
        member.setProvider(Provider.GOOGLE);
        member.setRole(Role.ROLE_USER);
        member.setNickname("코드스피드");
        member.setFcmToken("test-fcm-token");
        member.setProfileImg("");

        member = memberRepository.save(member);

        Member findMember = memberRepository.findById(member.getId()).orElseThrow(() -> {
            throw new NullPointerException("Member을(를) 찾을 수 없습니다");
        });
        logger.debug("member: {}", findMember);

        assertEquals(findMember.getEmail(), "tester2@example.com");
    }
}
