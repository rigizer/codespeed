package com.d208.cs.app.api.controller.home;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/home")
@RequiredArgsConstructor
@Tag(name = "Home", description = "Home 화면에서 사용하는 API")
public class HomeController {
    @GetMapping("/best-question")
    @Operation(description = "베스트 질문")
    public ResponseEntity bestQuestion()  {

        log.debug("best-question");
        return new ResponseEntity<>("best-question", HttpStatus.OK);
    }
}
