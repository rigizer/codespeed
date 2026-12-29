package com.d208.cs.app.api.service.aws;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;

/**
 * 파일 앞부분의 고유한 바이트로 판별한 이미지 형식.
 * 앱은 갤러리의 원본을 변환하지 않고 Content-Type을 항상 {@code image/*}로 보내므로, 파일 이름과 Content-Type은 믿지 않는다.
 */
public enum ImageType {
    JPEG("image/jpeg", "jpg"),
    PNG("image/png", "png"),
    GIF("image/gif", "gif"),
    WEBP("image/webp", "webp"),
    HEIC("image/heic", "heic"), // 고효율 형식으로 촬영하는 기기의 사진
    AVIF("image/avif", "avif");

    private static final Set<String> HEIC_BRANDS = Set.of("heic", "heix", "heim", "heis", "hevc", "hevx", "mif1", "msf1");
    private static final Set<String> AVIF_BRANDS = Set.of("avif", "avis");

    public final String contentType;
    public final String extension;

    ImageType(String contentType, String extension) {
        this.contentType = contentType;
        this.extension = extension;
    }

    public static Optional<ImageType> detect(byte[] file) {
        // 1바이트가 1글자로 바뀌는 문자 집합으로 비교한다
        String head = new String(Arrays.copyOf(file, 12), StandardCharsets.ISO_8859_1);

        if (head.startsWith("\u00ff\u00d8\u00ff")) return Optional.of(JPEG);
        if (head.startsWith("\u0089PNG\r\n\u001a\n")) return Optional.of(PNG);
        if (head.startsWith("GIF87a") || head.startsWith("GIF89a")) return Optional.of(GIF);
        if (head.startsWith("RIFF") && head.startsWith("WEBP", 8)) return Optional.of(WEBP);
        if (head.startsWith("ftyp", 4)) {
            String brand = head.substring(8);
            if (HEIC_BRANDS.contains(brand)) return Optional.of(HEIC);
            if (AVIF_BRANDS.contains(brand)) return Optional.of(AVIF);
        }
        return Optional.empty();
    }
}
