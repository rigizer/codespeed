package com.d208.cs.common.repository;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.type.Provider;
import com.d208.cs.common.type.Role;
import com.d208.cs.common.util.TimeUtils;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@EnableJpaRepositories(basePackages = "com.d208.cs.common.repository")
public class MemberRepositoryTest {
    private final Logger logger = LoggerFactory.getLogger(MemberRepositoryTest.class);

    @Autowired
    private MemberRepository memberRepository;

    @Test
    public void test() {
        Member member = new Member();
        member.setEmail("ssafy8th.gumi@gmail.com");
        member.setProvider(Provider.GOOGLE);
        member.setRole(Role.ROLE_USER);
        member.setName("한싸피");
        member.setNickname("코드스피드");
        member.setFcmToken("fIJP1A4CSMqznr9F3l0l8t:APA91bHxFF6uVqxzeVOnDjJkamMHsPIp8LF");
        member.setLevel(1);
        member.setExp(1);
        member.setLeave(false);

        memberRepository.save(member);

        Optional<Member> findMember = memberRepository.findById(1);
        logger.debug("test: {}", findMember.get().getEmail());
        System.out.println(findMember.get().getEmail());

//        Long time = findMember.get().getCreatedAt();
//        System.out.println(time);
//
//        LocalDateTime localDateTime = TimeUtils.toLocalDateTime(time);
//        System.out.println(localDateTime);
//
//        Long convTime = TimeUtils.toUnixTime(localDateTime);
//        System.out.println(convTime);

        assertEquals(findMember.get().getEmail(), "ssafy8th.gumi@gmail.com");
    }
}
