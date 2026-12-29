package com.d208.cs.app.api.controller.test;

import com.d208.cs.app.api.dto.DataResponseDTO;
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
public class TestController implements TestApi {
    @Override
    @GetMapping()
    public DataResponseDTO<String> success()  {
        return DataResponseDTO.<String>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("테스트 성공")
                .data("success")
                .build();
    }
}
