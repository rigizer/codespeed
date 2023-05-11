package com.d208.cs.app.api.controller.interview;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.interview.InterviewResultRequestDTO;
import com.d208.cs.app.api.dto.response.csstudy.CSStudyResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewPlayResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewResultResponseDTO;
import com.d208.cs.app.api.service.csstudy.CSStudyService;
import com.d208.cs.app.api.service.interview.InterviewService;
import com.d208.cs.common.entity.interview.Interview;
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

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/interview")
@RequiredArgsConstructor
@Tag(name = "Interview", description = "인터뷰")
public class InterviewController {
    private final InterviewService interviewService;
    private final CSStudyService csStudyService;

    @GetMapping("/{interviewId}")
    @Operation(summary = "인터뷰 질문/답변", description = "인터뷰 질문 및 답변 조회")
    @Parameters({
        @Parameter(name = "interviewId", description = "Interview ID")
    })
    public DataResponseDTO<?> getInterview(@PathVariable int interviewId) {
        Interview interview = interviewService.getInterview(interviewId);

        InterviewResponseDTO responseDTO = InterviewResponseDTO.builder()
                .questionId(interview.getId())
                .title(interview.getTitle())
                .content(interview.getContent())
                .build();

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("인터뷰 질문/답변을 정상적으로 조회했습니다")
                .data(responseDTO)
                .build();
    }

    @GetMapping("/history/{page}/{rowPerPage}")
    @Operation(summary = "모의 인터뷰 이용내역", description = "모의 인터뷰 이용내역")
    @Parameters({
            @Parameter(name = "page", description = "페이지 번호 (0부터 시작)")
            ,@Parameter(name = "rowPerPage", description = "페이지 당 아이템 수")
    })
    public DataResponseDTO<?> getInterviewHistory(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage
    ) {
        Page<InterviewPlayResponseDTO> interviewHistory = interviewService.getInterviewHistory(memberDetails.getMember(), page, rowPerPage);

        return DataResponseDTO.builder()
            .status(HttpStatus.OK.value())
            .statusName(HttpStatus.OK.name())
            .message("모의 인터뷰 이용내역을 정상적으로 조회했습니다")
            .data(interviewHistory)
            .build();
    }

    @GetMapping("/random")
    @Operation(summary = "랜덤 인터뷰 질문 목록", description = "랜덤한 인터뷰 질문/모범답안을 반환합니다")
    public DataResponseDTO<?> getInterviewList() {
        List<InterviewResponseDTO> interviewList = interviewService.getInterviewList();

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("랜덤 인터뷰 문제를 정상적으로 생성했습니다")
                .data(interviewList)
                .build();
    }

    @PostMapping("/result")
    @Operation(summary = "모의면접 결과기록 및 채점", description = "모의면접 결과기록 및 채점")
    public DataResponseDTO<?> interviewResult(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@RequestBody List<InterviewResultRequestDTO> interviewResult
            ) {
        List<InterviewResultResponseDTO> interviewResultResponseDTO = interviewService.interviewResult(memberDetails.getMember(), interviewResult);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("인터뷰 결과를 정상적으로 채점했습니다")
                .data(interviewResultResponseDTO)
                .build();
    }

    @GetMapping("/{categoryId}/{page}/{rowPerPage}")
    @Operation(summary = "카테고리별 기술면접질문 및 답변 목록", description = "카테고리별 기술면접질문 및 답변 목록")
    @Parameters({
            @Parameter(name = "categoryId", description = "카테고리 ID")
            ,@Parameter(name = "page", description = "페이지 번호 (0부터 시작)")
            ,@Parameter(name = "rowPerPage", description = "페이지 당 아이템 수")
    })
    public DataResponseDTO<?> getCSStudyList(
            @PathVariable(name = "categoryId") int categoryId
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage
    ) {
        Page<CSStudyResponseDTO> csStudyList = csStudyService.getCSStudyList(categoryId, page, rowPerPage);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("카테고리별 기술면접질문 및 답변목록을 정상적으로 조회했습니다")
                .data(csStudyList)
                .build();
    }
}
