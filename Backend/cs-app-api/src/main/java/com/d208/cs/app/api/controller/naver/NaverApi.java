package com.d208.cs.app.api.controller.naver;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.response.naver.VoiceResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

/** {@link NaverController}의 API 문서 */
@Tag(name = "음성", description = "면접 질문 음성(TTS)")
public interface NaverApi {

    @Operation(operationId = "getInterviewVoice", summary = "면접 질문 음성 주소", description = "질문을 읽어 주는 MP3 파일의 주소를 반환합니다. 음성 데이터가 아닌 JSON으로 응답합니다. 이미 만든 음성이 있으면 그 주소를 반환하고, 없으면 새로 만듭니다. 새로 만드는 횟수는 회원마다 1시간 단위로 제한됩니다.")
    @ApiResponse(responseCode = "200", description = "조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "등록된 면접 질문만 음성으로 만들 수 있습니다")
    @ApiResponse(responseCode = "429", description = "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요")
    @ApiResponse(responseCode = "500", description = "음성을 만들지 못했습니다. 잠시 후 다시 시도해 주세요 / 파일 업로드에 실패했습니다")
    DataResponseDTO<VoiceResponseDTO> clovaVoice(
            @Parameter(hidden = true) MemberDetails memberDetails,
            @Parameter(description = "등록된 면접 질문의 제목 전체", example = "프로세스와 스레드의 차이") String content);
}
