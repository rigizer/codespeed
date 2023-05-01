package com.d208.cs.app.api.controller.quiz;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.response.quiz.QuizResponseDTO;
import com.d208.cs.app.api.service.quiz.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/quiz")
@RequiredArgsConstructor
@Tag(name = "Quiz", description = "OX 퀴즈")
public class QuizController {
    private final QuizService quizService;

    @GetMapping("/random")
    @Operation(summary = "랜덤 퀴즈 목록", description = "랜덤한 OX 퀴즈 문제/정답을 반환합니다")
    public DataResponseDTO<?> getRandomQuiz() {
        List<QuizResponseDTO> randomQuiz = quizService.getRandomQuiz();

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("랜덤 퀴즈를 정상적으로 생성했습니다")
                .data(randomQuiz)
                .build();
    }
}
