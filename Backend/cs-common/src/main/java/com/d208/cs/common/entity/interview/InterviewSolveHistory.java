package com.d208.cs.common.entity.interview;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "INTERVIEW_SOLVE_HISTORY")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class InterviewSolveHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INTERVIEW_PLAY_HISTORY_ID")
    private InterviewPlayHistory interviewPlayHistory;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INTERVIEW_ID")
    private Interview interview;

    @NotNull
    @Column(length = 500)
    private String memberAnswer;

    @NotNull
    private int facialScore;

    @NotNull
    private boolean isCorrect;
}
