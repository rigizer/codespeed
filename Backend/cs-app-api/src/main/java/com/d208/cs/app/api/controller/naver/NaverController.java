package com.d208.cs.app.api.controller.naver;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.response.naver.VoiceResponseDTO;
import com.d208.cs.app.api.service.aws.AWSService;
import com.d208.cs.app.api.service.naver.NaverService;
import com.d208.cs.common.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@Slf4j
@RestController
@RequestMapping("/naver")
@RequiredArgsConstructor
@Tag(name = "Naver", description = "Naver")
public class NaverController {
    @Autowired
    NaverService naverService;

    @Autowired
    AWSService awsService;

    @GetMapping("/clova-voice/{content}")
    @Operation(description = "네이버 클로바 보이스 (TTS) MP3 생성")
    @Parameters({
            @Parameter(name = "content", description = "음성 생성 문구")
    })
    public DataResponseDTO<?> clovaVoice(@PathVariable(name = "content") String content) {
        if (StringUtils.isNullOrEmpty(content.trim())) {
            throw new RuntimeException("음성 생성 문구이(가) 없습니다");
        }

        File file = naverService.clovaVoice(content);
        VoiceResponseDTO voice = awsService.voiceUpload(file);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("보이스 (TTS) MP3 파일이 생성되었습니다")
                .data(voice)
                .build();
    }
}
