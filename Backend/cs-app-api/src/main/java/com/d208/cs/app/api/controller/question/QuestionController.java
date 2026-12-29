package com.d208.cs.app.api.controller.question;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.question.QuestionRequestDTO;
import com.d208.cs.app.api.dto.response.question.BestQuestionResponseDTO;
import com.d208.cs.app.api.dto.response.question.QuestionResponseDTO;
import com.d208.cs.app.api.service.question.QuestionService;
import com.d208.cs.common.entity.question.Question;
import com.d208.cs.common.util.network.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    @Operation(summary = "질문 목록", description = "카테고리에 해당하는 질문 목록을 보여줍니다")
    @Parameters({
        @Parameter(name = "page", description = "페이지 번호 (0부터 시작)")
        ,@Parameter(name = "rowPerPage", description = "페이지 당 아이템 수")
        ,@Parameter(name = "orderBy", description = "정렬 방식 (0: 최신순, 1: 좋아요순, 2: 답변많은순)")
        ,@Parameter(name = "categoryFilter", description = "특정 카테고리 조회 (예: 1,2,4), 전체 카테고리 조회 (예: 0)")
    })
    public DataResponseDTO<?> getList(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage
            ,@PathVariable(name = "orderBy") int orderBy
            ,@PathVariable(name = "categoryFilter", required = false) String categoryFilter) {
        // 전체 조회
        if (categoryFilter.trim().equals("0")) {
            categoryFilter = "";
        }

        Page<QuestionResponseDTO> questions = questionService.getList(memberDetails.getMember(), page, rowPerPage, orderBy, categoryFilter);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문목록을 정상적으로 조회했습니다")
                .data(questions)
                .build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "질문 조회", description = "questionId에 해당하는 질문을 조회합니다")
    @Parameters({
        @Parameter(name = "id", description = "질문 ID")
    })
    public DataResponseDTO<?> getDetail(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        QuestionResponseDTO question = questionService.getDetail(memberDetails.getMember(), id);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문을 정상적으로 조회했습니다")
                .data(question)
                .build();
    }

    @GetMapping("/bookmark/{page}/{rowPerPage}")
    @Operation(summary = "질문 북마크 내역", description = "질문 북마크 내역")
    @Parameters({
            @Parameter(name = "page", description = "페이지 번호 (0부터 시작)")
            ,@Parameter(name = "rowPerPage", description = "페이지 당 아이템 수")
    })
    public DataResponseDTO<?> getBookmarkHistory(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage
    ) {
        Page<QuestionResponseDTO> bookmarkHistory = questionService.getBookmarkHistory(memberDetails.getMember(), page, rowPerPage);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문 북마크 내역을 정상적으로 조회했습니다")
                .data(bookmarkHistory)
                .build();
    }

    @PostMapping()
    @Operation(summary = "질문 등록", description = "신규 질문을 등록합니다")
    public DataResponseDTO<?> insert(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@Valid @RequestBody QuestionRequestDTO question) {
        int id = questionService.insert(memberDetails.getMember(), question);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문을 정상적으로 등록했습니다")
                .data(id)
                .build();
    }

    @PatchMapping()
    @Operation(summary = "질문 수정", description = "questionId에 해당하는 질문을 수정합니다")
    public DataResponseDTO<?> update(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@Valid @RequestBody QuestionRequestDTO question) {
        int id = questionService.update(memberDetails.getMember(), question);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문을 정상적으로 수정했습니다")
                .data(id)
                .build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "질문 삭제", description = "questionId에 해당하는 질문을 삭제합니다")
    @Parameters({
        @Parameter(name = "id", description = "질문 ID")
    })
    public DataResponseDTO<?> delete(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        questionService.delete(memberDetails.getMember(), id);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문을 정상적으로 삭제했습니다")
                .data(id)
                .build();
    }

    @GetMapping("/best-question")
    @Operation(summary = "카테고리별 베스트 질문", description = "각 카테고리별 베스트 질문을 조회합니다")
    public DataResponseDTO<?> bestQuestionByCategory() {
        List<BestQuestionResponseDTO> bestQuestions = questionService.bestQuestionByCategory();

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("카테고리별 베스트 질문목록을 정상적으로 조회했습니다")
                .data(bestQuestions)
                .build();
    }

    @GetMapping("/like/{id}")
    @Operation(summary = "질문 좋아요", description = "질문 좋아요 (단, 좋아요가 되어있는 상태에서 요청하면 좋아요 취소)")
    @Parameters({
        @Parameter(name = "id", description = "질문 ID")
    })
    public DataResponseDTO<?> questionLike(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        boolean result = questionService.questionLike(memberDetails.getMember(), id);
        String message = result ? "질문 좋아요 등록" : "질문 좋아요 취소";

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message(message)
                .data(result)
                .build();
    }

    @GetMapping("/bookmark/{id}")
    @Operation(summary = "질문 북마크", description = "질문 북마크 (단, 북마크가 되어있는 상태에서 요청하면 북마크 취소)")
    @Parameters({
        @Parameter(name = "id", description = "질문 ID")
    })
    public DataResponseDTO<?> questionBookmark(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        boolean result = questionService.questionBookmark(memberDetails.getMember(), id);
        String message = result ? "질문 북마크 등록" : "질문 북마크 취소";

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message(message)
                .data(result)
                .build();
    }
}
