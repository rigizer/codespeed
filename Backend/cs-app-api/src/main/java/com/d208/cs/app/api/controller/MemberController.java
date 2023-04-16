package com.d208.cs.app.api.controller;

import com.d208.cs.common.entity.Member;
import com.d208.cs.common.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberRepository memberRepository;

    @GetMapping("/{memberId}")
    public String getMemberInfo(@PathVariable(name = "memberId") Long memberId)  {
        Optional<Member> member = memberRepository.findById(memberId);

        if (member.isEmpty())
            return "멤버가 없음";
        else
            return member.get().getName();
    }
}

