package com.d208.cs.common.entity.member;

import com.d208.cs.common.entity.base.BaseEntity;
import com.d208.cs.common.type.Provider;
import com.d208.cs.common.type.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.SQLDelete;

@Entity
@Table(name = "MEMBER", uniqueConstraints = @UniqueConstraint(name = "uk_member_email_provider", columnNames = {"email", "provider"}))
@Getter
@Setter
@ToString(exclude = "fcmToken")
@NoArgsConstructor
@DynamicUpdate // 바꾼 값만 저장해 동시에 바뀐 다른 값을 덮어쓰지 않음
@SQLDelete(sql = "UPDATE member SET IS_LEAVE = true WHERE ID = ?")
public class Member extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @Column(length = 50)
    private String email;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(255)") // 기존 컬럼 타입 유지 (Hibernate 6.2부터 enum 타입으로 생성됨)
    private Provider provider;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(255)") // 기존 컬럼 타입 유지 (Hibernate 6.2부터 enum 타입으로 생성됨)
    private Role role;

    @Column(length = 500)
    private String profileImg;

    @NotNull
    @Column(length = 50)
    private String nickname;

    @Column(length = 200)
    private String fcmToken;

    @NotNull
    private int level = 1;

    @NotNull
    private int exp = 0;

    @NotNull
    private boolean isLeave = Boolean.FALSE;

    @Builder
    public Member(int id, String email, Provider provider, Role role, String profileImg, String nickname, String fcmToken) {
        this.id = id;
        this.email = email;
        this.provider = provider;
        this.role = role;
        this.profileImg = profileImg;
        this.nickname = nickname;
        this.fcmToken = fcmToken;
    }
}