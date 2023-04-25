package com.d208.cs.app.api.controller.amazon;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.response.amazon.AudioResponseDTO;
import com.d208.cs.app.api.dto.response.amazon.ImageResponseDTO;
import com.d208.cs.app.api.service.aws.AWSService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/aws")
@RequiredArgsConstructor
@Tag(name = "AWS", description = "AWS 테스트 API")
public class AWSController {
    @Autowired
    AWSService awsService;

    @PostMapping(value = "/s3/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(description = "AWS S3 이미지 업로드")
    public DataResponseDTO<?> s3Image(@RequestPart MultipartFile multipartFile)  {
        ImageResponseDTO image = awsService.imageUpload(multipartFile);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("이미지를 정상적으로 저장했습니다")
                .data(image)
                .build();
    }

    @PostMapping(value = "/s3/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(description = "AWS S3 오디오 업로드")
    public DataResponseDTO<?> s3Audio(@RequestPart MultipartFile multipartFile)  {
        AudioResponseDTO audio = awsService.audioUpload(multipartFile);

        return DataResponseDTO.builder()
                .status(HttpStatus.OK.value())
                .statusName(HttpStatus.OK.name())
                .message("오디오를 정상적으로 저장했습니다")
                .data(audio)
                .build();
    }
}
