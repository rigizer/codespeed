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
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
public class InterviewController implements InterviewApi {
    private final InterviewService interviewService;
    private final CSStudyService csStudyService;

    @Override
    @GetMapping("/{interviewId}")
    public DataResponseDTO<InterviewResponseDTO> getInterview(@PathVariable int interviewId) {
        Interview interview = interviewService.getInterview(interviewId);

        InterviewResponseDTO responseDTO = InterviewResponseDTO.builder()
                .questionId(interview.getId())
                .title(interview.getTitle())
                .content(interview.getContent())
                .build();

        return DataResponseDTO.<InterviewResponseDTO>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("인터뷰 질문/답변을 정상적으로 조회했습니다")
                .data(responseDTO)
                .build();
    }

    @Override
    @GetMapping("/history/{page}/{rowPerPage}")
    public DataResponseDTO<Page<InterviewPlayResponseDTO>> getInterviewHistory(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage
    ) {
        Page<InterviewPlayResponseDTO> interviewHistory = interviewService.getInterviewHistory(memberDetails.getMember(), page, rowPerPage);

        return DataResponseDTO.<Page<InterviewPlayResponseDTO>>builder()
            .status(HttpStatus.OK.value())
            .statusName(HttpStatus.OK.name())
            .message("모의 인터뷰 이용내역을 정상적으로 조회했습니다")
            .data(interviewHistory)
            .build();
    }

    @Override
    @GetMapping("/random")
    public DataResponseDTO<List<InterviewResponseDTO>> getInterviewList() {
        List<InterviewResponseDTO> interviewList = interviewService.getInterviewList();

        return DataResponseDTO.<List<InterviewResponseDTO>>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("랜덤 인터뷰 문제를 정상적으로 생성했습니다")
                .data(interviewList)
                .build();
    }

    @Override
    @PostMapping("/result")
    public DataResponseDTO<List<InterviewResultResponseDTO>> interviewResult(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@RequestBody List<@NotNull(message = "면접 결과가 올바르지 않습니다") @Valid InterviewResultRequestDTO> interviewResult
            ) {
        List<InterviewResultResponseDTO> interviewResultResponseDTO = interviewService.interviewResult(memberDetails.getMember(), interviewResult);

        return DataResponseDTO.<List<InterviewResultResponseDTO>>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("인터뷰 결과를 정상적으로 채점했습니다")
                .data(interviewResultResponseDTO)
                .build();
    }

    @Override
    @GetMapping("/{categoryId}/{page}/{rowPerPage}")
    public DataResponseDTO<Page<CSStudyResponseDTO>> getCSStudyList(
            @PathVariable(name = "categoryId") int categoryId
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage
    ) {
        Page<CSStudyResponseDTO> csStudyList = csStudyService.getCSStudyList(categoryId, page, rowPerPage);

        return DataResponseDTO.<Page<CSStudyResponseDTO>>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("카테고리별 기술면접질문 및 답변목록을 정상적으로 조회했습니다")
                .data(csStudyList)
                .build();
    }
}
