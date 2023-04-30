package com.d208.cs.app.api.controller.test;

import com.d208.cs.app.api.dto.DataResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
@Tag(name = "Test", description = "테스트")
public class TestController {
    @GetMapping()
    @Operation(summary = "빌드 테스트", description = "빌드 테스트용 API 요청 (성공시 success 문자열 반환)")
    public DataResponseDTO<?> success()  {
        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("테스트 성공")
                .data("success")
                .build();
    }
}
