package com.d208.cs.app.api.service.quiz;

import com.d208.cs.app.api.dto.response.quiz.QuizResponseDTO;
import com.d208.cs.common.repository.quiz.QuizRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class QuizService {
    private final QuizRepository quizRepository;

    public List<QuizResponseDTO> getRandomQuiz() {
        // 전체 문제 목록 가져오기
        List<QuizResponseDTO> quizList = quizRepository.findRandomQuiz()
                .stream()
                .map(i -> QuizResponseDTO.builder()
                        .id(i.getId())
                        .question(i.getQuestion())
                        .answer(i.isAnswer() ? 1 : 0)
                        .comment(i.getComment())
                        .build()
                ).collect(Collectors.toList());

        if (quizList.size() < 10) {
            throw new RuntimeException("데이터베이스에 퀴즈 데이터가 부족해 랜덤 문제를 생성할 수 없습니다");
        }

        return quizList;
    }
}
