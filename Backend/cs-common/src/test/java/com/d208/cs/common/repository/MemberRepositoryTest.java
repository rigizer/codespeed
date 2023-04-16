package com.d208.cs.common.repository;

import com.d208.cs.common.entity.Member;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.Optional;

@DataJpaTest
@EnableJpaRepositories(basePackages = "com.d208.cs.common.repository")
public class MemberRepositoryTest {

    @Autowired
    private MemberRepository memberRepository;

    @Test
    public void memberTest() {
        Member member = new Member("e", "e");
        memberRepository.save(member);

        Optional<Member> findMember = memberRepository.findById(1L);
        System.out.println(findMember.get().getEmail());
    }
}
