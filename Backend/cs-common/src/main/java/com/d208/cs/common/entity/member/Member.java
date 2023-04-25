package com.d208.cs.common.entity.member;

import com.d208.cs.common.entity.base.BaseEntity;
import com.d208.cs.common.type.Provider;
import com.d208.cs.common.type.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "MEMBER")
@Getter
@Setter
@ToString(exclude = "fcmToken")
@NoArgsConstructor
public class Member extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @Column(length = 50)
    private String email;

    @NotNull
    private Provider provider;

    @NotNull
    private Role role;

    @NotNull
    @Column(length = 50)
    private String name;

    @NotNull
    @Column(length = 50)
    private String nickname;

    @NotNull
    @Column(length = 200)
    private String fcmToken;

    @NotNull
    private int level;

    @NotNull
    private int exp;

    @NotNull
    private boolean isLeave;

//    public Member(int id, String email, Provider provider, Role role, String name, String nickname, String fcmToken, int level, int exp, boolean isLeave) {
//        this.id = id;
//        this.email = email;
//        this.provider = provider;
//        this.role = role;
//        this.name = name;
//        this.nickname = nickname;
//        this.fcmToken = fcmToken;
//        this.level = level;
//        this.exp = exp;
//        this.isLeave = isLeave;
//    }
}