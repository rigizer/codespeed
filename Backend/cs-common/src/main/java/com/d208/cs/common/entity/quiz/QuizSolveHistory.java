package com.d208.cs.common.entity.quiz;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "QUIZ_SOLVE_HISTORY")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class QuizSolveHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "QUIZ_PLAY_HISTORY")
    private QuizPlayHistory quizPlayHistory;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "QUIZ_ID")
    private Quiz quiz;

    @NotNull
    private boolean isCorrect;
}
