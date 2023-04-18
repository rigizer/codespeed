package com.d208.cs.common.entity.member;

import com.d208.cs.common.type.Provider;
import com.d208.cs.common.type.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "MEMBER")
@Getter
@Setter
@NoArgsConstructor
public class Member {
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

    @NotNull
    private Long regDt;

    @NotNull
    private Long uptDt;
}