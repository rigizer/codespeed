package com.d208.cs.app.api.controller.naver;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.MemberDetails;
import com.d208.cs.app.api.dto.response.naver.VoiceResponseDTO;
import com.d208.cs.app.api.service.naver.NaverService;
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
public class NaverController implements NaverApi {
    private final NaverService naverService;

    @Override
    @GetMapping("/clova-voice/{content}")
    public DataResponseDTO<VoiceResponseDTO> clovaVoice(
            @AuthenticationPrincipal MemberDetails memberDetails
            ,@PathVariable(name = "content") String content) {
        VoiceResponseDTO voice = naverService.clovaVoice(memberDetails.getMember(), content);

        return DataResponseDTO.<VoiceResponseDTO>builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("보이스 (TTS) MP3 파일이 생성되었습니다")
                .data(voice)
                .build();
    }
}
