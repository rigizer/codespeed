package com.d208.cs.app.api.controller.interview;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.interview.InterviewResultRequestDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewResultResponseDTO;
import com.d208.cs.app.api.service.interview.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/interview")
@RequiredArgsConstructor
@Tag(name = "Interview", description = "인터뷰")
public class InterviewController {
    private final InterviewService interviewService;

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

    @GetMapping("/result")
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
}
