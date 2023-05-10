package com.d208.cs.common.repository.member;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.type.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Integer> {
    Optional<Member> findMemberByEmail(String email);
    Optional<Member> findByNickname(String nickname);
    Optional<Member> findByEmailAndProvider(String email, Provider provider);
}