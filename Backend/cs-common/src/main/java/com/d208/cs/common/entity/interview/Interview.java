package com.d208.cs.common.entity.interview;

import com.d208.cs.common.entity.base.BaseEntity;
import com.d208.cs.common.entity.category.Category;
import com.d208.cs.common.entity.member.Member;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "INTERVIEW")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Interview extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MEMBER_ID")
    private Member member;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CATEGORY_ID")
    private Category category;

    @NotNull
    @Column(length = 200)
    private String title;

    @NotNull
    @Column(length = 200)
    private String content;
}
