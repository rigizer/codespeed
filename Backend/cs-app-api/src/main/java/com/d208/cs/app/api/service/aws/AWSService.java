package com.d208.cs.app.api.service.aws;

import com.d208.cs.app.api.dto.response.amazon.AudioResponseDTO;
import com.d208.cs.app.api.dto.response.amazon.ImageResponseDTO;
import com.d208.cs.app.api.dto.response.naver.VoiceResponseDTO;
import com.d208.cs.common.entity.amazon.AWSS3History;
import com.d208.cs.common.repository.amazon.AWSS3HistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.File;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AWSService {
    private final S3Client s3Client;
    private final AWSS3HistoryRepository awss3HistoryRepository;

    @Value("${cloud.aws.s3.bucket}")
    private String bucket;

    @Value("${cloud.aws.s3.base-url}")
    private String baseUrl;

    public ImageResponseDTO imageUpload(MultipartFile file) {
        String imageUrl = fileUpload("image", file);

        return ImageResponseDTO.builder()
                .imageUrl(imageUrl)
                .build();
    }

    public AudioResponseDTO audioUpload(MultipartFile file) {
        String audioUrl = fileUpload("audio", file);

        return AudioResponseDTO.builder()
                .audioUrl(audioUrl)
                .build();
    }

    public VoiceResponseDTO voiceUpload(File file) {
        String voiceUrl = fileUpload("audio", file);

        return VoiceResponseDTO.builder()
                .voiceUrl(voiceUrl)
                .build();
    }

    // File Upload
    private String fileUpload(String directory, File file) {
        if (file == null) {
            throw new NullPointerException("정상적인 파일 형태가 아닙니다");
        }

        try {
            String fileFullName = file.getName();
            String fileName = FilenameUtils.getBaseName(file.getName());
            String fileExtension = FilenameUtils.getExtension(file.getName());
            String s3FileName = fileName + "_" + UUID.randomUUID() + "." + fileExtension;
            String contentType = "audio/mp3";
            Long size = file.length();

            // 저장 객체의 형식은 SDK 1.x가 mp3 확장자로 추론하던 값을 유지
            putObject(directory + "/" + s3FileName, "audio/mpeg", RequestBody.fromFile(file));
            String fileUrl = getUrl(directory + "/" + s3FileName);

            historyLog(fileUrl, contentType, size, s3FileName, fileExtension);

            return fileUrl;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AWS S3 파일 업로드 실패");
        }
    }

    // Multipart Upload
    private String fileUpload(String directory, MultipartFile file) {
        if (file == null) {
            throw new NullPointerException("정상적인 파일 형태가 아닙니다");
        }

        try {
            String fileFullName = file.getOriginalFilename();
            String fileName = FilenameUtils.getBaseName(file.getOriginalFilename());
            String fileExtension = FilenameUtils.getExtension(file.getOriginalFilename());
            String s3FileName = fileName + "_" + UUID.randomUUID() + "." + fileExtension;
            String contentType = file.getContentType();
            Long size = file.getSize();

            putObject(directory + "/" + s3FileName, contentType, RequestBody.fromInputStream(file.getInputStream(), size));
            String fileUrl = getUrl(directory + "/" + s3FileName);

            historyLog(fileUrl, contentType, size, s3FileName, fileExtension);

            return fileUrl;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AWS S3 파일 업로드 실패");
        }
    }

    private void putObject(String key, String contentType, RequestBody requestBody) {
        s3Client.putObject(request -> request.bucket(bucket).key(key).contentType(contentType), requestBody);
    }

    private String getUrl(String key) {
        return s3Client.utilities().getUrl(request -> request.bucket(bucket).key(key)).toString();
    }

    private void historyLog(String fileUrl, String contentType, Long size, String name, String extensions) {
        AWSS3History awss3History = new AWSS3History();
        awss3History.setFileUrl(fileUrl);
        awss3History.setContentType(contentType);
        awss3History.setSize(size);
        awss3History.setName(name);
        awss3History.setExtension(extensions);

        awss3HistoryRepository.save(awss3History);
    }
}
