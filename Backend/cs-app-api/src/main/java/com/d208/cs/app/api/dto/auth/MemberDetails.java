package com.d208.cs.app.api.dto.auth;

import com.d208.cs.common.entity.member.Member;
import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;


/** Member 정보에 권한 정보 담기
 */
@Getter
public class MemberDetails extends User {

    private final Member member;

    public MemberDetails(Member member) {
        super(member.getEmail(), "", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        this.member = member;
    }
}