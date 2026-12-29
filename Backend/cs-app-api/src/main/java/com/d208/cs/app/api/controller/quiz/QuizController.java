package com.d208.cs.app.api.controller.quiz;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.quiz.QuizRequestDTO;
import com.d208.cs.app.api.dto.response.quiz.QuizResponseDTO;
import com.d208.cs.app.api.dto.response.quiz.QuizResultResponseDTO;
import com.d208.cs.app.api.service.quiz.QuizService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/quiz")
@RequiredArgsConstructor
public class QuizController implements QuizApi {
    private final QuizService quizService;

    @Override
    @GetMapping("/random")
    public DataResponseDTO<List<QuizResponseDTO>> getRandomQuiz() {
        List<QuizResponseDTO> randomQuiz = quizService.getRandomQuiz();

        return DataResponseDTO.<List<QuizResponseDTO>>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("랜덤 퀴즈를 정상적으로 생성했습니다")
                .data(randomQuiz)
                .build();
    }

    @Override
    @PostMapping("/result")
    public DataResponseDTO<QuizResultResponseDTO> quizResult(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@RequestBody List<@NotNull(message = "퀴즈 결과가 올바르지 않습니다") @Valid QuizRequestDTO> quizData) {
        QuizResultResponseDTO quizResultResponseDTO = quizService.quizResult(memberDetails.getMember(), quizData);

        return DataResponseDTO.<QuizResultResponseDTO>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("퀴즈 결과를 정상적으로 채점했습니다")
                .data(quizResultResponseDTO)
                .build();
    }
}
