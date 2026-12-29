package com.d208.cs.common.entity.question;

import com.d208.cs.common.entity.base.BaseEntity;
import com.d208.cs.common.entity.category.Category;
import com.d208.cs.common.entity.member.Member;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "QUESTION")
@Getter
@Setter
@ToString
@NoArgsConstructor
@SQLDelete(sql = "UPDATE question SET IS_DELETED = true WHERE ID = ?")
@SQLRestriction("IS_DELETED = false")
public class Question extends BaseEntity {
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
    String title;

    @NotNull
    private boolean isDeleted = Boolean.FALSE;
}
