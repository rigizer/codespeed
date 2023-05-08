package com.d208.cs.app.api.controller.csstudy;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.response.csstudy.CSStudyResponseDTO;
import com.d208.cs.app.api.service.csstudy.CSStudyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/cs-study")
@RequiredArgsConstructor
@Tag(name = "CS Study", description = "기술면접모아보기")
public class CSStudyController {
    private final CSStudyService csStudyService;

    @GetMapping("/{categoryId}/{page}/{rowPerPage}")
    @Operation(summary = "카테고리별 기술면접질문 및 답변 목록", description = "카테고리별 기술면접질문 및 답변 목록")
    @Parameters({
            @Parameter(name = "categoryId", description = "카테고리 ID")
            ,@Parameter(name = "page", description = "페이지 번호 (0부터 시작)")
            ,@Parameter(name = "rowPerPage", description = "페이지 당 아이템 수")
    })
    public DataResponseDTO<?> getCSStudyList(
            @PathVariable(name = "categoryId") int categoryId
            ,@PathVariable(name = "page") int page
            ,@PathVariable(name = "rowPerPage") int rowPerPage
    ) {
        Page<CSStudyResponseDTO> csStudyList = csStudyService.getCSStudyList(categoryId, page, rowPerPage);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("카테고리별 기술면접질문 및 답변목록을 정상적으로 조회했습니다")
                .data(csStudyList)
                .build();
    }
}
