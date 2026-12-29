package com.d208.cs.common.repository.member;

import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.type.Provider;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Integer> {
    boolean existsByNickname(String nickname);

    // 같은 회원이 중복 저장되어 있으면 먼저 가입한 행을 쓴다
    Optional<Member> findFirstByEmailAndProviderOrderById(String email, Provider provider);

    /** 같은 회원의 요청이 동시에 처리되지 않도록 잠근다. 트랜잭션에서 가장 먼저 호출해야 한다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Member m WHERE m.id = :id")
    Optional<Member> findByIdForUpdate(int id);

    // 푸시 알림을 받을 수 있는 회원
    @Query("SELECT m FROM Member m WHERE m.isLeave = false AND TRIM(m.fcmToken) <> ''")
    List<Member> findAllNotificationTargets();
}
