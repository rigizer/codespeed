package com.d208.cs.app.api.controller.question;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.question.QuestionRequestDTO;
import com.d208.cs.app.api.dto.response.question.BestQuestionResponseDTO;
import com.d208.cs.app.api.dto.response.question.QuestionResponseDTO;
import com.d208.cs.app.api.service.question.QuestionService;
import com.d208.cs.common.entity.question.Question;
import com.d208.cs.common.util.network.BaseResponse;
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
public class QuestionController implements QuestionApi {
    private final QuestionService questionService;

    @Override
    @GetMapping("/list/{page}/{rowPerPage}/{orderBy}/{categoryFilter}")
    public DataResponseDTO<Page<QuestionResponseDTO>> getList(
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

        return DataResponseDTO.<Page<QuestionResponseDTO>>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문목록을 정상적으로 조회했습니다")
                .data(questions)
                .build();
    }

    @Override
    @GetMapping("/{id}")
    public DataResponseDTO<QuestionResponseDTO> getDetail(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        QuestionResponseDTO question = questionService.getDetail(memberDetails.getMember(), id);

        return DataResponseDTO.<QuestionResponseDTO>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문을 정상적으로 조회했습니다")
                .data(question)
                .build();
    }

    @Override
    @GetMapping("/bookmark/{page}/{rowPerPage}")
    public DataResponseDTO<Page<QuestionResponseDTO>> getBookmarkHistory(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage
    ) {
        Page<QuestionResponseDTO> bookmarkHistory = questionService.getBookmarkHistory(memberDetails.getMember(), page, rowPerPage);

        return DataResponseDTO.<Page<QuestionResponseDTO>>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문 북마크 내역을 정상적으로 조회했습니다")
                .data(bookmarkHistory)
                .build();
    }

    @Override
    @PostMapping()
    public DataResponseDTO<Integer> insert(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@Valid @RequestBody QuestionRequestDTO question) {
        int id = questionService.insert(memberDetails.getMember(), question);

        return DataResponseDTO.<Integer>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문을 정상적으로 등록했습니다")
                .data(id)
                .build();
    }

    @Override
    @PatchMapping()
    public DataResponseDTO<Integer> update(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@Valid @RequestBody QuestionRequestDTO question) {
        int id = questionService.update(memberDetails.getMember(), question);

        return DataResponseDTO.<Integer>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문을 정상적으로 수정했습니다")
                .data(id)
                .build();
    }

    @Override
    @DeleteMapping("/{id}")
    public DataResponseDTO<Integer> delete(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        questionService.delete(memberDetails.getMember(), id);

        return DataResponseDTO.<Integer>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("질문을 정상적으로 삭제했습니다")
                .data(id)
                .build();
    }

    @Override
    @GetMapping("/best-question")
    public DataResponseDTO<List<BestQuestionResponseDTO>> bestQuestionByCategory() {
        List<BestQuestionResponseDTO> bestQuestions = questionService.bestQuestionByCategory();

        return DataResponseDTO.<List<BestQuestionResponseDTO>>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("카테고리별 베스트 질문목록을 정상적으로 조회했습니다")
                .data(bestQuestions)
                .build();
    }

    @Override
    @GetMapping("/like/{id}")
    public DataResponseDTO<Boolean> questionLike(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        boolean result = questionService.questionLike(memberDetails.getMember(), id);
        String message = result ? "질문 좋아요 등록" : "질문 좋아요 취소";

        return DataResponseDTO.<Boolean>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message(message)
                .data(result)
                .build();
    }

    @Override
    @GetMapping("/bookmark/{id}")
    public DataResponseDTO<Boolean> questionBookmark(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "id") int id) {
        boolean result = questionService.questionBookmark(memberDetails.getMember(), id);
        String message = result ? "질문 북마크 등록" : "질문 북마크 취소";

        return DataResponseDTO.<Boolean>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message(message)
                .data(result)
                .build();
    }
}
