package com.d208.cs.common.repository.interview;

import com.d208.cs.common.config.QuerydslConfiguration;
import com.d208.cs.common.entity.interview.InterviewPlayHistory;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.type.Provider;
import com.d208.cs.common.type.Role;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Import(QuerydslConfiguration.class)
@EnableJpaRepositories(basePackages = "com.d208.cs.common.repository")
public class InterviewPlayHistoryRepositoryTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private InterviewPlayHistoryRepository interviewPlayHistoryRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Test
    public void test() {
        Member member = new Member();
        member.setEmail("ssafy8th.gumi@gmail.com");
        member.setProvider(Provider.GOOGLE);
        member.setRole(Role.ROLE_USER);
        member.setNickname("코드스피드");
        member.setFcmToken("fIJP1A4CSMqznr9F3l0l8t:APA91bHxFF6uVqxzeVOnDjJkamMHsPIp8LF");
        member.setProfileImg("");

        member = memberRepository.save(member);

        InterviewPlayHistory interviewPlayHistory = new InterviewPlayHistory();
        interviewPlayHistory.setMember(member);

        interviewPlayHistory = interviewPlayHistoryRepository.save(interviewPlayHistory);

        InterviewPlayHistory history = interviewPlayHistoryRepository.findById(interviewPlayHistory.getId()).orElseThrow(() -> {
            throw new NullPointerException("InterviewPlayHistory을(를) 찾을 수 없습니다");
        });
        logger.debug("interviewPlayHistory: {}", history);

        assertEquals(history.getMember().getEmail(), "ssafy8th.gumi@gmail.com");
    }
}
