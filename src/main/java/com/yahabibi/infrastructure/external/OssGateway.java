package com.yahabibi.infrastructure.external;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class OssGateway {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final long MAX_SIZE = 5 * 1024 * 1024;

    private final String endpoint;
    private final String accessKeyId;
    private final String accessKeySecret;
    private final String bucket;
    private final String cdnDomain;

    public OssGateway(@Value("${oss.endpoint}") String endpoint,
                      @Value("${oss.access-key-id:}") String accessKeyId,
                      @Value("${oss.access-key-secret:}") String accessKeySecret,
                      @Value("${oss.bucket}") String bucket,
                      @Value("${oss.cdn-domain}") String cdnDomain) {
        this.endpoint = endpoint;
        this.accessKeyId = accessKeyId;
        this.accessKeySecret = accessKeySecret;
        this.bucket = bucket;
        this.cdnDomain = cdnDomain;
    }

    public String upload(MultipartFile file) {
        String extension = validate(file);
        String key = "yahabibi/images/"
            + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
            + "/" + UUID.randomUUID() + "." + extension;
        if (accessKeyId == null || accessKeyId.isBlank()
            || accessKeySecret == null || accessKeySecret.isBlank()) {
            return cdnDomain + "/" + key;
        }
        OSS client = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        try {
            client.putObject(bucket, key, file.getInputStream());
            return cdnDomain + "/" + key;
        } catch (IOException ex) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "Upload failed");
        } finally {
            client.shutdown();
        }
    }

    private static String validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "file is required");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BizException(ErrorCode.BAD_REQUEST, "file cannot exceed 5MB");
        }
        String original = file.getOriginalFilename();
        String extension = "";
        if (original != null && original.contains(".")) {
            extension = original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Unsupported image type");
        }
        return extension;
    }
}
