package com.d208.cs.app.api.controller.question;

import com.d208.cs.app.api.service.question.AnswerService;
import com.d208.cs.common.dto.request.question.AnswerRequestDTO;
import com.d208.cs.common.entity.question.Answer;
import com.d208.cs.common.util.network.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/answer")
@RequiredArgsConstructor
@Tag(name = "Answer", description = "답변")
public class AnswerController {
    @Autowired
    AnswerService answerService;

    @GetMapping("/{questionId}/list/{page}/{rowPerPage}")
    @Operation(description = "답변 목록")
    @Parameters({
        @Parameter(name = "questionId", description = "질문 ID")
        ,@Parameter(name = "page", description = "페이지 번호 (0부터 시작)")
        ,@Parameter(name = "rowPerPage", description = "페이지 당 아이템 수")
    })
    public ResponseEntity<?> getList(
            @PathVariable(name = "questionId") int questionId
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage) {
        Page<Answer> answers = answerService.getList(questionId, page, rowPerPage);

        return BaseResponse.toResponseEntity(HttpStatus.OK, answers);
    }

    @GetMapping("/{answerId}")
    @Operation(description = "답변 조회")
    @Parameters({
        @Parameter(name = "answerId", description = "답변 ID")
    })
    public ResponseEntity<?> getDetail(@PathVariable(name = "id") int id) {
        Answer answer = answerService.getDetail(id);

        return BaseResponse.toResponseEntity(HttpStatus.OK, answer);
    }

    @PostMapping()
    @Operation(description = "답변 등록")
    public ResponseEntity<?> insert(@RequestBody AnswerRequestDTO answer) {
        int id = answerService.insert(answer);

        return BaseResponse.toResponseEntity(HttpStatus.OK, id);
    }

    @PatchMapping()
    @Operation(description = "답변 수정")
    public ResponseEntity<?> update(@RequestBody AnswerRequestDTO answer) {
        int id = answerService.update(answer);

        return BaseResponse.toResponseEntity(HttpStatus.OK, id);
    }

    @DeleteMapping()
    @Operation(description = "답변 삭제")
    @Parameters({
        @Parameter(name = "id", description = "답변 ID")
    })
    public ResponseEntity<?> delete(@PathVariable(name = "id") int id) {
        answerService.delete(id);

        return BaseResponse.toResponseEntity(HttpStatus.OK, id);
    }

    @GetMapping("/best-answer/{questionId}")
    @Operation(description = "베스트 답변")
    @Parameters({
        @Parameter(name = "questionId", description = "질문 ID")
    })
    public ResponseEntity<?> bestAnswer(@PathVariable(name = "questionId") int questionId) {
        Answer answer = answerService.bestAnswer(questionId);

        return BaseResponse.toResponseEntity(HttpStatus.OK, answer);
    }
}
