package com.d208.cs.app.api.controller.interview;

import com.d208.cs.app.api.config.openapi.PageNumber;
import com.d208.cs.app.api.config.openapi.RowPerPage;
import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.interview.InterviewResultRequestDTO;
import com.d208.cs.app.api.dto.response.csstudy.CSStudyResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewPlayResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewResultResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;

import java.util.List;

/** {@link InterviewController}의 API 문서 */
@Tag(name = "면접", description = "AI 모의 면접과 기술 면접 모아보기")
public interface InterviewApi {

    @Operation(operationId = "getInterview", summary = "면접 질문 조회", description = "면접 질문과 모범 답안을 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "해당하는 인터뷰 질문을 찾을 수 없습니다")
    DataResponseDTO<InterviewResponseDTO> getInterview(
            @Parameter(description = "면접 질문 ID", example = "1") int interviewId);

    @Operation(operationId = "getInterviewHistory", summary = "모의 면접 내역", description = "내가 본 모의 면접을 최신순으로 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "존재하지 않는 사용자입니다")
    DataResponseDTO<Page<InterviewPlayResponseDTO>> getInterviewHistory(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @PageNumber int page,
            @RowPerPage int rowPerPage);

    @Operation(operationId = "getRandomInterviews", summary = "랜덤 면접 질문 목록", description = "모의 면접에 쓸 무작위 질문 3개를 조회합니다. 모범 답안(content)은 항상 null입니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "데이터베이스에 인터뷰 문제 데이터가 부족해 랜덤 문제를 생성할 수 없습니다")
    DataResponseDTO<List<InterviewResponseDTO>> getInterviewList();

    @Operation(operationId = "submitInterviewResult", summary = "모의 면접 채점", description = "답변을 AI로 채점하고 결과를 저장합니다. 3개보다 많이 보내면 마지막 3개만 채점하고, 500자를 넘는 답변은 앞 500자만 채점합니다. 빈 답변은 오답입니다. 회원마다 1시간 동안 호출할 수 있는 횟수가 제한됩니다.")
    @ApiResponse(responseCode = "200", description = "채점 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "면접 결과가 올바르지 않습니다")
    @ApiResponse(responseCode = "404", description = "해당하는 인터뷰 질문을 찾을 수 없습니다")
    @ApiResponse(responseCode = "429", description = "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요")
    @ApiResponse(responseCode = "500", description = "답변을 채점하지 못했습니다. 잠시 후 다시 시도해 주세요")
    DataResponseDTO<List<InterviewResultResponseDTO>> interviewResult(
            @Parameter(hidden = true) MemberDetails memberDetails,
            List<@NotNull(message = "면접 결과가 올바르지 않습니다") @Valid InterviewResultRequestDTO> interviewResult);

    @Operation(operationId = "getInterviewsByCategory", summary = "기술 면접 모아보기", description = "카테고리의 면접 질문과 모범 답안을 등록순으로 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "존재하지 않는 카테고리 ID 입니다")
    DataResponseDTO<Page<CSStudyResponseDTO>> getCSStudyList(
            @Parameter(description = "카테고리 ID", example = "1") int categoryId,
            @PageNumber int page,
            @RowPerPage int rowPerPage);
}
