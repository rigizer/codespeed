package com.d208.cs.app.api.controller.question;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.response.question.AnswerResponseDTO;
import com.d208.cs.app.api.service.question.AnswerService;
import com.d208.cs.app.api.dto.request.question.AnswerRequestDTO;
import jakarta.validation.Valid;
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
public class AnswerController implements AnswerApi {
    private final AnswerService answerService;

    @Override
    @GetMapping("/{questionId}/list/{page}/{rowPerPage}")
    public DataResponseDTO<Page<AnswerResponseDTO>> getList(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "questionId") int questionId
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage) {
        Page<AnswerResponseDTO> answers = answerService.getList(memberDetails.getMember(), questionId, page, rowPerPage);

        return DataResponseDTO.<Page<AnswerResponseDTO>>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("답변목록을 정상적으로 조회했습니다")
                .data(answers)
                .build();
    }

    @Override
    @GetMapping("/{id}")
    public DataResponseDTO<AnswerResponseDTO> getDetail(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        AnswerResponseDTO answer = answerService.getDetail(memberDetails.getMember(), id);

        return DataResponseDTO.<AnswerResponseDTO>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("답변을 정상적으로 조회했습니다")
                .data(answer)
                .build();
    }

    @Override
    @PostMapping()
    public DataResponseDTO<Integer> insert(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@Valid @RequestBody AnswerRequestDTO answer) {
        int id = answerService.insert(memberDetails.getMember(), answer);

        return DataResponseDTO.<Integer>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("답변을 정상적으로 등록했습니다")
                .data(id)
                .build();
    }

    @Override
    @PatchMapping()
    public DataResponseDTO<Integer> update(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@Valid @RequestBody AnswerRequestDTO answer) {
        int id = answerService.update(memberDetails.getMember(), answer);

        return DataResponseDTO.<Integer>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("답변을 정상적으로 수정했습니다")
                .data(id)
                .build();
    }

    @Override
    @DeleteMapping("/{id}")
    public DataResponseDTO<Integer> delete(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        answerService.delete(memberDetails.getMember(), id);

        return DataResponseDTO.<Integer>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문을 정상적으로 삭제했습니다")
                .data(id)
                .build();
    }

    @Override
    @GetMapping("/best-answer/{questionId}")
    public DataResponseDTO<AnswerResponseDTO> bestAnswer(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "questionId") int questionId) {
        AnswerResponseDTO answer = answerService.bestAnswer(memberDetails.getMember(), questionId);

        return DataResponseDTO.<AnswerResponseDTO>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("베스트 답변목록을 정상적으로 조회했습니다")
                .data(answer)
                .build();
    }

    @Override
    @GetMapping("/like/{id}")
    public DataResponseDTO<Boolean> answerLike(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        boolean result = answerService.answerLike(memberDetails.getMember(), id);
        String message = result ? "답변 좋아요 등록" : "답변 좋아요 취소";

        return DataResponseDTO.<Boolean>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message(message)
                .data(result)
                .build();
    }
}
