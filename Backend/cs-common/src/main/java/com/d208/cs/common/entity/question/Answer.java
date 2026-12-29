package com.d208.cs.common.entity.question;

import com.d208.cs.common.entity.base.BaseEntity;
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
@Table(name = "ANSWER")
@Getter
@Setter
@ToString
@NoArgsConstructor
@SQLDelete(sql = "UPDATE answer SET IS_DELETED = true WHERE ID = ?")
@SQLRestriction("IS_DELETED = false")
public class Answer extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MEMBER_ID")
    private Member member;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "QUESTION_ID")
    private Question question;

    @NotNull
    @Column(length = 200)
    private String content;

    @NotNull
    private boolean isDeleted = Boolean.FALSE;
}
