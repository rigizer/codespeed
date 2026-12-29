package com.d208.cs.app.api.controller.question;

import com.d208.cs.app.api.config.openapi.PageNumber;
import com.d208.cs.app.api.config.openapi.RowPerPage;
import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.question.AnswerRequestDTO;
import com.d208.cs.app.api.dto.response.question.AnswerResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;

/** {@link AnswerController}의 API 문서 */
@Tag(name = "답변", description = "예상 질문에 달린 답변")
public interface AnswerApi {

    @Operation(operationId = "getAnswers", summary = "답변 목록", description = "질문에 달린 답변을 좋아요가 많은 순으로 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "존재하지 않는 게시물입니다 / 글 목록 조회이(가) 실패했습니다")
    DataResponseDTO<Page<AnswerResponseDTO>> getList(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "질문 ID", example = "1") int questionId,
            @PageNumber int page,
            @RowPerPage int rowPerPage);

    @Operation(operationId = "getAnswer", summary = "답변 조회", description = "답변 하나를 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "존재하지 않는 게시물입니다")
    DataResponseDTO<AnswerResponseDTO> getDetail(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "답변 ID", example = "1") int id);

    @Operation(operationId = "createAnswer", summary = "답변 등록", description = "답변을 등록하고 새 답변의 ID를 반환합니다. answerId는 쓰지 않습니다.")
    @ApiResponse(responseCode = "200", description = "등록 성공. data는 답변 ID", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "글 내용이(가) 없습니다 / 200자를 초과할 수 없습니다")
    @ApiResponse(responseCode = "404", description = "존재하지 않는 질문입니다")
    @ApiResponse(responseCode = "500", description = "글 저장이(가) 실패했습니다")
    DataResponseDTO<Integer> insert(
            @Parameter(hidden = true) MemberDetails memberDetails,
            AnswerRequestDTO answer);

    @Operation(operationId = "updateAnswer", summary = "답변 수정", description = "내가 쓴 답변의 내용을 수정합니다. questionId는 쓰지 않습니다.")
    @ApiResponse(responseCode = "200", description = "수정 성공. data는 답변 ID", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "글 내용이(가) 없습니다 / 200자를 초과할 수 없습니다")
    @ApiResponse(responseCode = "500", description = "존재하지 않는 게시물입니다 / 작성자가 아닙니다 / 글 수정이(가) 실패했습니다")
    DataResponseDTO<Integer> update(
            @Parameter(hidden = true) MemberDetails memberDetails,
            AnswerRequestDTO answer);

    @Operation(operationId = "deleteAnswer", summary = "답변 삭제", description = "내가 쓴 답변을 삭제합니다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공. data는 답변 ID", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "존재하지 않는 게시물입니다 / 작성자가 아닙니다 / 글 삭제이(가) 실패했습니다")
    DataResponseDTO<Integer> delete(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "답변 ID", example = "1") int id);

    @Operation(operationId = "getBestAnswer", summary = "베스트 답변", description = "질문의 베스트 답변을 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공. 답변이 없으면 data는 null", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "존재하지 않는 게시물입니다")
    DataResponseDTO<AnswerResponseDTO> bestAnswer(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "질문 ID", example = "1") int questionId);

    @Operation(operationId = "toggleAnswerLike", summary = "답변 좋아요 등록·취소", description = "호출할 때마다 좋아요를 등록하거나 취소합니다. GET이지만 데이터를 바꿉니다.")
    @ApiResponse(responseCode = "200", description = "처리 성공. data가 true면 등록, false면 취소", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "존재하지 않는 게시물입니다")
    DataResponseDTO<Boolean> answerLike(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "답변 ID", example = "1") int id);
}
