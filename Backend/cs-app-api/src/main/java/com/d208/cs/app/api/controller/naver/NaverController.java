package com.d208.cs.app.api.controller.naver;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.response.naver.VoiceResponseDTO;
import com.d208.cs.app.api.service.naver.NaverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/naver")
@RequiredArgsConstructor
@Tag(name = "Naver", description = "네이버")
public class NaverController {
    private final NaverService naverService;

    @GetMapping("/clova-voice/{content}")
    @Operation(summary = "네이버 클로바 보이스 음성파일 URL", description = "네이버 클로바 보이스를 이용해 MP3 파일을 생성 후, AWS S3에 업로드 한 URL을 반환합니다")
    @Parameters({
            @Parameter(name = "content", description = "등록된 면접 질문")
    })
    public DataResponseDTO<?> clovaVoice(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "content") String content) {
        VoiceResponseDTO voice = naverService.clovaVoice(memberDetails.getMember(), content);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("보이스 (TTS) MP3 파일이 생성되었습니다")
                .data(voice)
                .build();
    }
}
