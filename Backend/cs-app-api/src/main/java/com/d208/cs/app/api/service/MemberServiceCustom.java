package com.d208.cs.app.api.service;

import com.d208.cs.common.entity.Member;
import com.d208.cs.common.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberServiceCustom {

    private final MemberRepository memberRepository;

    public Long signup (Member member) {
        return memberRepository.save(member).getId();
    }
}