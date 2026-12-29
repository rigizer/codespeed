package com.d208.cs.app.api.service.aws;

import com.d208.cs.app.api.dto.response.amazon.ImageResponseDTO;
import com.d208.cs.app.api.dto.response.naver.VoiceResponseDTO;
import com.d208.cs.common.entity.amazon.AWSS3History;
import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.repository.amazon.AWSS3HistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AWSService {
    private final S3Client s3Client;
    private final AWSS3HistoryRepository awss3HistoryRepository;

    @Value("${cloud.aws.s3.bucket}")
    private String bucket;

    public ImageResponseDTO imageUpload(MultipartFile file) {
        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            throw new ServiceException("파일 업로드에 실패했습니다", e);
        }
        ImageType type = ImageType.detect(content)
                .orElseThrow(() -> new ServiceException(HttpStatus.BAD_REQUEST, "지원하지 않는 이미지 형식입니다"));

        return ImageResponseDTO.builder()
                .imageUrl(upload("image", content, type.extension, type.contentType))
                .build();
    }

    public VoiceResponseDTO voiceUpload(File file) {
        byte[] mp3;
        try {
            mp3 = Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new ServiceException("파일 업로드에 실패했습니다", e);
        }
        return VoiceResponseDTO.builder()
                .voiceUrl(upload("audio", mp3, "mp3", "audio/mpeg"))
                .build();
    }

    private String upload(String directory, byte[] content, String extension, String contentType) {
        String name = UUID.randomUUID() + "." + extension;
        String key = directory + "/" + name;
        try {
            s3Client.putObject(request -> request.bucket(bucket).key(key).contentType(contentType), RequestBody.fromBytes(content));
        } catch (SdkException e) {
            throw new ServiceException("파일 업로드에 실패했습니다", e);
        }

        String url = s3Client.utilities().getUrl(request -> request.bucket(bucket).key(key)).toString();
        historyLog(url, contentType, content.length, name, extension);
        return url;
    }

    private void historyLog(String fileUrl, String contentType, long size, String name, String extension) {
        AWSS3History awss3History = new AWSS3History();
        awss3History.setFileUrl(fileUrl);
        awss3History.setContentType(contentType);
        awss3History.setSize(size);
        awss3History.setName(name);
        awss3History.setExtension(extension);

        awss3HistoryRepository.save(awss3History);
    }
}
