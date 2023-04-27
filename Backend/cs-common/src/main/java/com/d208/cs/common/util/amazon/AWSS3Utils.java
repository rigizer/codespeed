package com.d208.cs.common.util.amazon;

import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.d208.cs.common.entity.amazon.AWSS3History;
import com.d208.cs.common.repository.amazon.AWSS3HistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

@Slf4j
@Transactional
@Component
@RequiredArgsConstructor
public class AWSS3Utils {
    private static AmazonS3Client amazonS3Client;

    private static AWSS3HistoryRepository awss3HistoryRepository;

    private static String BUCKET_NAME;

    private static String BASE_URL;

    @Value("${cloud.aws.s3.bucket}")
    private void setBucketName(String bucketName) {
        this.BUCKET_NAME = bucketName;
    }

    @Value("${cloud.aws.s3.base-url}")
    private void setBaseUrl(String baseUrl) {
        this.BASE_URL = baseUrl;
    }

    @Autowired
    private void setAmazonS3Client(AmazonS3Client amazonS3Client) {
        this.amazonS3Client = amazonS3Client;
    }

    @Autowired
    private void setAWSS3HistoryRepository(AWSS3HistoryRepository awss3HistoryRepository) {
        this.awss3HistoryRepository = awss3HistoryRepository;
    }

    public static String imageUpload(MultipartFile file) {
        return fileUpload("image", file);
    }

    public static String audioUpload(MultipartFile file) {
        return fileUpload("audio", file);
    }

    public static String voiceUpload(File file) {
        String fileUrl = fileUpload("voice", file);
        file.delete();

        return fileUrl;
    }

    private static String fileUpload(String directory, File file) {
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

            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            metadata.setContentLength(size);
            // metadata.setContentLength(file.getInputStream().available());

            amazonS3Client.putObject(BUCKET_NAME, directory + "/" + s3FileName, file);
            String fileUrl = amazonS3Client.getUrl(BUCKET_NAME, directory + "/" + s3FileName).toString();

            return fileUrl;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AWS S3 파일 업로드 실패");
        }
    }

    private static String fileUpload(String directory, MultipartFile file) {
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

            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            metadata.setContentLength(size);
            // metadata.setContentLength(file.getInputStream().available());

            amazonS3Client.putObject(BUCKET_NAME, directory + "/" + s3FileName, file.getInputStream(), metadata);
            String fileUrl = amazonS3Client.getUrl(BUCKET_NAME, directory + "/" + s3FileName).toString();

            historyLog(fileUrl, contentType, size, s3FileName, fileExtension);

            return fileUrl;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AWS S3 파일 업로드 실패");
        }
    }

    private static void historyLog(String fileUrl, String contentType, Long size, String name, String extensions) {
        AWSS3History awss3History = new AWSS3History();
        awss3History.setFileUrl(fileUrl);
        awss3History.setContentType(contentType);
        awss3History.setSize(size);
        awss3History.setName(name);
        awss3History.setExtension(extensions);

        awss3HistoryRepository.save(awss3History);
    }
}
