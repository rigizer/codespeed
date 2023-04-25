package com.d208.cs.app.api.service.aws;

import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.ObjectMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AWSService {
    private final AmazonS3Client amazonS3Client;

    @Value("${cloud.aws.s3.bucket}")
    private String bucket;

    @Value("${cloud.aws.s3.base-url}")
    private String baseUrl;

    public String imageUpload(MultipartFile file) {
        return fileUpload("image", file);
    }

    public String audioUpload(MultipartFile file) {
        return fileUpload("audio", file);
    }

    public String fileUpload(String directory, MultipartFile file) {
        if (file == null) {
            throw new NullPointerException("정상적인 파일 형태가 아닙니다");
        }

        try {
            String fileFullName = file.getOriginalFilename();

            String fileName = FilenameUtils.getBaseName(file.getOriginalFilename());
            String fileExtension = FilenameUtils.getExtension(file.getOriginalFilename());

            String s3FileName = fileName + "_" + UUID.randomUUID() + "." + fileExtension;

            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());
            metadata.setContentLength(file.getSize());
            // metadata.setContentLength(file.getInputStream().available());

            amazonS3Client.putObject(bucket, directory + "/" + s3FileName, file.getInputStream(), metadata);

            return amazonS3Client.getUrl(bucket, directory + "/" + s3FileName).toString();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AWS S3 파일 업로드 실패");
        }
    }
}
