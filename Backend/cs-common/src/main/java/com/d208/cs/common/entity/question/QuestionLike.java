package com.d208.cs.common.entity.question;

import com.d208.cs.common.entity.base.BaseEntity;
import com.d208.cs.common.entity.member.Member;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "QUESTION_LIKE", uniqueConstraints = @UniqueConstraint(name = "uk_question_like_member", columnNames = {"member_id", "question_id"}))
@Getter
@Setter
@ToString
@NoArgsConstructor
public class QuestionLike extends BaseEntity {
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
}
