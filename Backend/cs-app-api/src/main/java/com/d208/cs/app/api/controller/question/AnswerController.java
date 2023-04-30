package com.d208.cs.app.api.controller.question;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.response.question.AnswerResponseDTO;
import com.d208.cs.app.api.service.question.AnswerService;
import com.d208.cs.app.api.dto.request.question.AnswerRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/answer")
@RequiredArgsConstructor
@Tag(name = "Answer", description = "답변")
public class AnswerController {
    private final AnswerService answerService;

    @GetMapping("/{questionId}/list/{page}/{rowPerPage}")
    @Operation(description = "답변 목록")
    @Parameters({
        @Parameter(name = "questionId", description = "질문 ID")
        ,@Parameter(name = "page", description = "페이지 번호 (0부터 시작)")
        ,@Parameter(name = "rowPerPage", description = "페이지 당 아이템 수")
    })
    public DataResponseDTO<?> getList(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "questionId") int questionId
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage) {
        Page<AnswerResponseDTO> answers = answerService.getList(memberDetails.getMember(), questionId, page, rowPerPage);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("답변목록을 정상적으로 조회했습니다")
                .data(answers)
                .build();
    }

    @GetMapping("/{id}")
    @Operation(description = "답변 조회")
    @Parameters({
        @Parameter(name = "id", description = "답변 ID")
    })
    public DataResponseDTO<?> getDetail(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        AnswerResponseDTO answer = answerService.getDetail(memberDetails.getMember(), id);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("답변을 정상적으로 조회했습니다")
                .data(answer)
                .build();
    }

    @PostMapping()
    @Operation(description = "답변 등록")
    public DataResponseDTO<?> insert(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@RequestBody AnswerRequestDTO answer) {
        int id = answerService.insert(memberDetails.getMember(), answer);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("답변을 정상적으로 등록했습니다")
                .data(id)
                .build();
    }

    @PatchMapping()
    @Operation(description = "답변 수정")
    public DataResponseDTO<?> update(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@RequestBody AnswerRequestDTO answer) {
        int id = answerService.update(memberDetails.getMember(), answer);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("답변을 정상적으로 수정했습니다")
                .data(id)
                .build();
    }

    @DeleteMapping("/{id}")
    @Operation(description = "답변 삭제")
    @Parameters({
        @Parameter(name = "id", description = "답변 ID")
    })
    public DataResponseDTO<?> delete(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        answerService.delete(memberDetails.getMember(), id);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문을 정상적으로 삭제했습니다")
                .data(id)
                .build();
    }

    @GetMapping("/best-answer/{questionId}")
    @Operation(description = "베스트 답변")
    @Parameters({
        @Parameter(name = "questionId", description = "질문 ID")
    })
    public DataResponseDTO<?> bestAnswer(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "questionId") int questionId) {
        AnswerResponseDTO answer = answerService.bestAnswer(memberDetails.getMember(), questionId);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("베스트 답변목록을 정상적으로 조회했습니다")
                .data(answer)
                .build();
    }

    @GetMapping("/like/{id}")
    @Operation(description = "답변 좋아요 (단, 좋아요가 되어있는 상태에서 요청하면 좋아요 취소)")
    @Parameters({
        @Parameter(name = "id", description = "답변 ID")
    })
    public DataResponseDTO<?> answerLike(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        boolean result = answerService.answerLike(memberDetails.getMember(), id);
        String message = result ? "답변 좋아요 등록" : "답변 좋아요 취소";

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message(message)
                .data(result)
                .build();
    }
}
