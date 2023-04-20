package com.d208.cs.app.api.controller.home;

import com.d208.cs.app.api.service.question.QuestionService;
import com.d208.cs.common.entity.question.Question;
import com.d208.cs.common.util.network.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/home")
@RequiredArgsConstructor
@Tag(name = "Home", description = "Home 화면에서 사용하는 API")
public class HomeController {
    @Autowired
    QuestionService questionService;

    @GetMapping("/best-question")
    @Operation(description = "카테고리별 베스트 질문")
    public ResponseEntity<?> bestQuestionByCategory() {
        List<Question> questions = questionService.bestQuestionByCategory();

        return BaseResponse.toResponseEntity(HttpStatus.OK, questions);
    }
}
