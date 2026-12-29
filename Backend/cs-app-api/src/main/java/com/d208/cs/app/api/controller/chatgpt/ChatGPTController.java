package com.d208.cs.app.api.controller.chatgpt;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.response.chatgpt.ChatGPTResponseDTO;
import com.d208.cs.app.api.service.chatgpt.ChatGPTService;
import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.util.StringUtils;
import com.d208.cs.common.util.network.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/chatgpt")
@RequiredArgsConstructor
@Tag(name = "ChatGPT", description = "ChatGPT")
public class ChatGPTController {
    private final ChatGPTService chatGPTService;

    @GetMapping("/{content}")
    @Operation(summary = "ChatGPT 질문", description = "ChatGPT에게 질문하면 답변합니다")
    @Parameters({
        @Parameter(name = "content", description = "질의문")
    })
    public DataResponseDTO<?> chatgpt(@PathVariable(name = "content") String content) {
        if (StringUtils.isNullOrEmpty(content.trim())) {
            throw new ServiceException("질의문이 없습니다");
        }

        String comment = chatGPTService.chatgpt(content);

        ChatGPTResponseDTO dto = ChatGPTResponseDTO.builder()
                .comment(comment)
                .build();

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("ChatGPT API를 정상적으로 조회했습니다")
                .data(dto)
                .build();
    }
}
