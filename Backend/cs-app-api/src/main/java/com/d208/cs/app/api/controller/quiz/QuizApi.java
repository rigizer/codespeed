package com.d208.cs.app.api.controller.quiz;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.quiz.QuizRequestDTO;
import com.d208.cs.app.api.dto.response.quiz.QuizResponseDTO;
import com.d208.cs.app.api.dto.response.quiz.QuizResultResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** {@link QuizController}의 API 문서 */
@Tag(name = "퀴즈", description = "OX 퀴즈")
public interface QuizApi {

    @Operation(operationId = "getRandomQuizzes", summary = "랜덤 퀴즈 목록", description = "무작위 OX 퀴즈 10문제를 정답, 해설과 함께 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "데이터베이스에 퀴즈 데이터가 부족해 랜덤 문제를 생성할 수 없습니다")
    DataResponseDTO<List<QuizResponseDTO>> getRandomQuiz();

    @Operation(operationId = "submitQuizResult", summary = "퀴즈 채점", description = "푼 문제를 채점하고 맞힌 문제마다 경험치 5를 더합니다. 서로 다른 문제를 10개까지 보낼 수 있습니다.")
    @ApiResponse(responseCode = "200", description = "채점 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "퀴즈 결과가 올바르지 않습니다")
    @ApiResponse(responseCode = "404", description = "퀴즈 ID에 해당하는 데이터를 찾을 수 없습니다 / 회원정보를 찾을 수 없습니다.")
    DataResponseDTO<QuizResultResponseDTO> quizResult(
            @Parameter(hidden = true) MemberDetails memberDetails,
            List<@NotNull(message = "퀴즈 결과가 올바르지 않습니다") @Valid QuizRequestDTO> quizData);
}
