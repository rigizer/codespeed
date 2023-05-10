package com.d208.cs.common.repository.interview;

import com.d208.cs.common.config.QuerydslConfiguration;
import com.d208.cs.common.entity.category.Category;
import com.d208.cs.common.entity.interview.Interview;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.repository.category.CategoryRepository;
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
public class InterviewRepositoryTest {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private InterviewRepository interviewRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private CategoryRepository categoryRepository;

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

        Category category = new Category();
        category.setName("네트워크");
        category = categoryRepository.save(category);

        Interview interview = new Interview();
        interview.setMember(member);
        interview.setCategory(category);
        interview.setTitle("TCP와 UDP의 차이는 무엇인가요?");
        interview.setContent("TCP는 신뢰성이 중요한 프로토콜이며, 파일을 전송할때 사용합니다. UDP는 연속성이 중요한 프로토콜이며, 실시간 영상을 전송할때 사용합니다.");

        interview = interviewRepository.save(interview);

        Interview findInterview = interviewRepository.findById(interview.getId()).orElseThrow(() -> {
           throw new NullPointerException("Interview을(를) 찾을 수 없습니다");
        });
        logger.debug("interview: {}", findInterview);

        assertEquals(findInterview.getCategory().getName(), "네트워크");
    }
}
