package com.d208.cs.app.api.controller.question;

import com.d208.cs.app.api.config.openapi.PageNumber;
import com.d208.cs.app.api.config.openapi.RowPerPage;
import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.request.question.QuestionRequestDTO;
import com.d208.cs.app.api.dto.response.question.BestQuestionResponseDTO;
import com.d208.cs.app.api.dto.response.question.QuestionResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;

import java.util.List;

/** {@link QuestionController}의 API 문서 */
@Tag(name = "질문", description = "기술 면접 예상 질문 게시판")
public interface QuestionApi {

    @Operation(operationId = "getQuestions", summary = "질문 목록", description = "질문을 정렬하고 카테고리로 걸러 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "글 목록 조회이(가) 실패했습니다")
    DataResponseDTO<Page<QuestionResponseDTO>> getList(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @PageNumber int page,
            @RowPerPage int rowPerPage,
            @Parameter(description = "정렬 방식 (0: 최신순, 1: 좋아요순, 2: 답변 많은 순). 그 밖의 값은 최신순", example = "0") int orderBy,
            @Parameter(description = "카테고리 ID를 쉼표로 연결 (예: 1,2,4). 0이면 전체", example = "0") String categoryFilter);

    @Operation(operationId = "getQuestion", summary = "질문 조회", description = "질문 하나를 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "존재하지 않는 게시물입니다")
    DataResponseDTO<QuestionResponseDTO> getDetail(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "질문 ID", example = "1") int id);

    @Operation(operationId = "getBookmarkedQuestions", summary = "북마크한 질문 목록", description = "내가 북마크한 질문을 최신순으로 조회합니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "해당하는 사용자를 찾을 수 없습니다")
    DataResponseDTO<Page<QuestionResponseDTO>> getBookmarkHistory(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @PageNumber int page,
            @RowPerPage int rowPerPage);

    @Operation(operationId = "createQuestion", summary = "질문 등록", description = "질문을 등록하고 새 질문의 ID를 반환합니다. questionId는 쓰지 않습니다.")
    @ApiResponse(responseCode = "200", description = "등록 성공. data는 질문 ID", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "글 내용이(가) 없습니다 / 200자를 초과할 수 없습니다")
    @ApiResponse(responseCode = "500", description = "존재하지 않는 카테고리입니다 / 글 저장이(가) 실패했습니다")
    DataResponseDTO<Integer> insert(
            @Parameter(hidden = true) MemberDetails memberDetails,
            QuestionRequestDTO question);

    @Operation(operationId = "updateQuestion", summary = "질문 수정", description = "내가 쓴 질문의 카테고리와 내용을 수정합니다.")
    @ApiResponse(responseCode = "200", description = "수정 성공. data는 질문 ID", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "글 내용이(가) 없습니다 / 200자를 초과할 수 없습니다")
    @ApiResponse(responseCode = "500", description = "존재하지 않는 카테고리입니다 / 존재하지 않는 게시물입니다 / 작성자가 아닙니다 / 글 수정이(가) 실패했습니다")
    DataResponseDTO<Integer> update(
            @Parameter(hidden = true) MemberDetails memberDetails,
            QuestionRequestDTO question);

    @Operation(operationId = "deleteQuestion", summary = "질문 삭제", description = "내가 쓴 질문을 삭제합니다.")
    @ApiResponse(responseCode = "200", description = "삭제 성공. data는 질문 ID", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "존재하지 않는 게시물입니다 / 작성자가 아닙니다 / 글 삭제이(가) 실패했습니다")
    DataResponseDTO<Integer> delete(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "질문 ID", example = "1") int id);

    @Operation(operationId = "getBestQuestions", summary = "카테고리별 베스트 질문", description = "카테고리마다 좋아요가 가장 많은 질문을 하나씩 카테고리 ID 순으로 조회합니다. 좋아요 수가 같으면 최신 질문입니다. 질문이 없는 카테고리는 목록에서 빠지며, 모두 없으면 빈 목록입니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "카테고리 조회 중 오류가 발생했습니다")
    DataResponseDTO<List<BestQuestionResponseDTO>> bestQuestionByCategory();

    @Operation(operationId = "toggleQuestionLike", summary = "질문 좋아요 등록·취소", description = "호출할 때마다 좋아요를 등록하거나 취소합니다. GET이지만 데이터를 바꿉니다.")
    @ApiResponse(responseCode = "200", description = "처리 성공. data가 true면 등록, false면 취소", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "존재하지 않는 게시물입니다")
    DataResponseDTO<Boolean> questionLike(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "질문 ID", example = "1") int id);

    @Operation(operationId = "toggleQuestionBookmark", summary = "질문 북마크 등록·취소", description = "호출할 때마다 북마크를 등록하거나 취소합니다. GET이지만 데이터를 바꿉니다.")
    @ApiResponse(responseCode = "200", description = "처리 성공. data가 true면 등록, false면 취소", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = "존재하지 않는 게시물입니다")
    DataResponseDTO<Boolean> questionBookmark(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "질문 ID", example = "1") int id);
}
