package com.d208.cs.app.api.controller.test;

import com.d208.cs.app.api.dto.DataResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

/** {@link TestController}의 API 문서 */
@Tag(name = "서버 확인", description = "서버 동작 확인")
public interface TestApi {

    @Operation(operationId = "ping", summary = "서버 동작 확인", description = "서버가 응답하면 success를 반환합니다. 로그인하지 않아도 됩니다.")
    @ApiResponse(responseCode = "200", description = "정상 동작", useReturnTypeSchema = true)
    DataResponseDTO<String> success();
}
