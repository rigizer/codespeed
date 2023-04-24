package com.d208.cs.app.api.controller.question;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.response.BestQuestionResponseDTO;
import com.d208.cs.app.api.service.question.QuestionService;
import com.d208.cs.app.api.dto.request.question.QuestionRequestDTO;
import com.d208.cs.common.entity.question.Question;
import com.d208.cs.common.util.network.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/question")
@RequiredArgsConstructor
@Tag(name = "Question", description = "질문")
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping("/list/{page}/{rowPerPage}/{orderBy}/{categoryFilter}")
    @Operation(description = "질문 목록")
    @Parameters({
        @Parameter(name = "page", description = "페이지 번호 (0부터 시작)")
        ,@Parameter(name = "rowPerPage", description = "페이지 당 아이템 수")
        ,@Parameter(name = "orderBy", description = "정렬 방식 (0: 최신순, 1: 추천순)")
        ,@Parameter(name = "categoryFilter", description = "특정 카테고리 조회 (예: 1,2,4), 전체 카테고리 조회 (예: 0)")
    })
    public ResponseEntity<?> getList(
            @PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage
            ,@PathVariable(name = "orderBy") int orderBy
            ,@PathVariable(name = "categoryFilter", required = false) String categoryFilter) {
        // 전체 조회
        if (categoryFilter == "0") {
            categoryFilter = "";
        }

        Page<Question> questions = questionService.getList(page, rowPerPage, orderBy, categoryFilter);

        return BaseResponse.toResponseEntity(HttpStatus.OK, questions);
    }

    @GetMapping("/{id}")
    @Operation(description = "질문 조회")
    @Parameters({
        @Parameter(name = "id", description = "질문 ID")
    })
    public ResponseEntity<?> getDetail(@PathVariable(name = "id") int id) {
        Question question = questionService.getDetail(id);

        return BaseResponse.toResponseEntity(HttpStatus.OK, question);
    }

    @PostMapping()
    @Operation(description = "질문 등록")
    public ResponseEntity<?> insert(@RequestBody QuestionRequestDTO question) {
        int id = questionService.insert(question);

        return BaseResponse.toResponseEntity(HttpStatus.OK, id);
    }

    @PatchMapping()
    @Operation(description = "질문 수정")
    public ResponseEntity<?> update(@RequestBody QuestionRequestDTO question) {
        int id = questionService.update(question);

        return BaseResponse.toResponseEntity(HttpStatus.OK, id);
    }

    @DeleteMapping()
    @Operation(description = "질문 삭제")
    @Parameters({
        @Parameter(name = "id", description = "질문 ID")
    })
    public ResponseEntity<?> delete(@PathVariable(name = "id") int id) {
        questionService.delete(id);

        return BaseResponse.toResponseEntity(HttpStatus.OK, id);
    }

    @GetMapping("/best-question")
    @Operation(description = "카테고리별 베스트 질문")
    public DataResponseDTO<?> bestQuestionByCategory() {
        List<BestQuestionResponseDTO> bestQuestionResponseDTOList = questionService.bestQuestionByCategory();

        return DataResponseDTO.builder()
                .statusCode(HttpStatus.OK.value())
                .statusMessage("카테고리별 베스트 질문목록을 정상적으로 전송했습니다.")
                .statusName(HttpStatus.OK.name())
                .data(bestQuestionResponseDTOList)
                .build();
    }
}
