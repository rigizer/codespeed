package com.d208.cs.app.api.controller.question;

import com.d208.cs.app.api.service.question.QuestionService;
import com.d208.cs.common.entity.question.Question;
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

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/question")
@RequiredArgsConstructor
@Tag(name = "Question", description = "질문")
public class QuestionController {
    @Autowired
    QuestionService questionService;

    @GetMapping("/list/{page}/{rowPerPage}/{orderBy}/{categoryFilter}")
    @Operation(description = "질문 목록")
    @Parameters({
        @Parameter(name = "page", description = "페이지 번호 (0부터 시작)")
        ,@Parameter(name = "rowPerPage", description = "페이지 당 아이템 수")
        ,@Parameter(name = "orderBy", description = "정렬 방식 (0: 최신순, 1: 추천순)")
        ,@Parameter(name = "categoryFilter", description = "카테고리 필터 (예: 0,1,4)")
    })
    public ResponseEntity<?> questionList(
            @PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage
            ,@PathVariable(name = "orderBy") int orderBy
            ,@PathVariable(name = "categoryFilter", required = false) String categoryFilter) {
        List<Integer> filter = Arrays.asList(
                    categoryFilter
                    .replace(" ", "")
                    .split(",")
                ).stream()
                .map(i -> Integer.parseInt(i))
                .collect(Collectors.toList());

        Page<Question> questions = questionService.questionList(page, rowPerPage, orderBy, categoryFilter);

        return BaseResponse.toResponseEntity(HttpStatus.OK, questions);
    }

    @GetMapping("/{id}")
    @Operation(description = "질문 조회")
    @Parameters({
        @Parameter(name = "id", description = "질문 id")
    })
    public ResponseEntity<?> questionDetail(@PathVariable(name = "id") int id) {
        Question question = questionService.questionDetail(id);

        return BaseResponse.toResponseEntity(HttpStatus.OK, question);
    }

    @PostMapping()
    @Operation(description = "질문 등록")
    public ResponseEntity<?> insertQuestion(@RequestBody Question question) {
        question = questionService.insertQuestion(question);

        return BaseResponse.toResponseEntity(HttpStatus.OK, question.getId());
    }

    @PatchMapping()
    @Operation(description = "질문 수정")
    public ResponseEntity<?> updateQuestion(@RequestBody Question question) {
        question = questionService.updateQuestion(question);

        return BaseResponse.toResponseEntity(HttpStatus.OK, question.getId());
    }

    @DeleteMapping()
    @Operation(description = "질문 삭제")
    @Parameters({
        @Parameter(name = "id", description = "질문 id")
    })
    public ResponseEntity<?> deleteQuestion(@PathVariable(name = "id") int id) {
        questionService.deleteQuestion(id);

        return BaseResponse.toResponseEntity(HttpStatus.OK, id);
    }
}
