package com.yahabibi.application.service;

import com.yahabibi.common.RateLimitService;
import com.yahabibi.infrastructure.auth.UserContext;
import com.yahabibi.infrastructure.external.ContentSafetyGateway;
import com.yahabibi.infrastructure.external.OssGateway;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UploadAppService {

    private final OssGateway ossGateway;
    private final ContentSafetyGateway contentSafetyGateway;
    private final RateLimitService rateLimitService;

    public String upload(MultipartFile file) {
        Long userId = UserContext.require();
        rateLimitService.check("upload:" + userId, 10, Duration.ofMinutes(1));
        contentSafetyGateway.checkImageFile("upload", file);
        return ossGateway.upload(file);
    }
}
