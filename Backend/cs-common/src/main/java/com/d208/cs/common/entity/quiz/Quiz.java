package com.d208.cs.common.entity.quiz;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "QUIZ")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Quiz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @Column(length = 200)
    private String question;

    @NotNull
    private boolean answer;

    @NotNull
    @Column(length = 200)
    private String comment;
}
