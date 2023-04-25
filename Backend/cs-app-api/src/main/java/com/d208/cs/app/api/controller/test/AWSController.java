package com.d208.cs.app.api.controller.test;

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
    public ResponseEntity s3Image(@RequestPart MultipartFile multipartFile)  {
        String imageUrl = awsService.imageUpload(multipartFile);

        return new ResponseEntity<>(imageUrl, HttpStatus.OK);
    }

    @PostMapping(value = "/s3/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(description = "AWS S3 오디오 업로드")
    public ResponseEntity s3Audio()  {

        log.debug("success");
        return new ResponseEntity<>("success", HttpStatus.OK);
    }
}
