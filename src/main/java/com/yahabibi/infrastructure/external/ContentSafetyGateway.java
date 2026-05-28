package com.yahabibi.infrastructure.external;

import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class ContentSafetyGateway {

    private static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";
    private static final String MSG_SEC_CHECK_URL = "https://api.weixin.qq.com/wxa/msg_sec_check";
    private static final String IMG_SEC_CHECK_URL = "https://api.weixin.qq.com/wxa/img_sec_check";
    private static final String BLOCK_TEST_TOKEN = "blocked-test-token";
    private static final int MAX_IMAGE_BYTES = 5 * 1024 * 1024;

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${wechat.appid:}")
    private String appid;

    @Value("${wechat.secret:}")
    private String secret;

    @Value("${wechat.content-safety.mock-enabled:true}")
    private boolean mockEnabled;

    @Value("${oss.cdn-domain:}")
    private String ossCdnDomain;

    private String accessToken;
    private long accessTokenExpiresAt;

    public void checkText(String scene, String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        if (shouldMock()) {
            localTextCheck(scene, text);
            return;
        }
        String url = UriComponentsBuilder.fromHttpUrl(MSG_SEC_CHECK_URL)
            .queryParam("access_token", getAccessToken())
            .toUriString();
        Map<String, Object> body = Map.of(
            "content", text,
            "version", 2,
            "scene", 2
        );
        checkWechatResponse(scene, restTemplate.postForObject(url, body, Map.class));
    }

    public void checkImageFile(String scene, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return;
        }
        if (shouldMock()) {
            localTextCheck(scene, file.getOriginalFilename());
            return;
        }
        try {
            checkImageBytes(scene, file.getOriginalFilename(), file.getBytes());
        } catch (IOException ex) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Unable to read image file");
        }
    }

    public void checkImages(String scene, List<String> images) {
        if (images == null || images.isEmpty()) {
            return;
        }
        for (String image : images) {
            String imageUrl = image == null ? "" : image.trim();
            if (imageUrl.isBlank()) {
                continue;
            }
            localTextCheck(scene, imageUrl);
            if (shouldMock()) {
                continue;
            }
            if (!isAllowedImageUrl(imageUrl)) {
                throw new BizException(ErrorCode.BAD_REQUEST, "Image URL must come from the configured upload CDN");
            }
            checkImageBytes(scene, filenameFromUrl(imageUrl), downloadImage(imageUrl));
        }
    }

    private void localTextCheck(String scene, String text) {
        if (text != null && text.contains(BLOCK_TEST_TOKEN)) {
            throw new BizException(ErrorCode.CONTENT_BLOCKED, scene + " content did not pass safety check");
        }
    }

    private void checkImageBytes(String scene, String filename, byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Image is empty");
        }
        if (bytes.length > MAX_IMAGE_BYTES) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Image cannot exceed 5MB");
        }
        String url = UriComponentsBuilder.fromHttpUrl(IMG_SEC_CHECK_URL)
            .queryParam("access_token", getAccessToken())
            .toUriString();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("media", new NamedByteArrayResource(bytes, filename));
        checkWechatResponse(scene, restTemplate.postForObject(url, new HttpEntity<>(body, headers), Map.class));
    }

    private byte[] downloadImage(String imageUrl) {
        try {
            byte[] bytes = restTemplate.execute(imageUrl, HttpMethod.GET, null, response -> {
                MediaType contentType = response.getHeaders().getContentType();
                if (contentType != null && !"image".equalsIgnoreCase(contentType.getType())) {
                    throw new BizException(ErrorCode.BAD_REQUEST, "Image URL does not point to an image");
                }
                if (response.getBody() == null) {
                    throw new BizException(ErrorCode.BAD_REQUEST, "Image is empty");
                }
                return response.getBody().readNBytes(MAX_IMAGE_BYTES + 1);
            });
            if (bytes == null || bytes.length == 0) {
                throw new BizException(ErrorCode.BAD_REQUEST, "Image is empty");
            }
            if (bytes.length > MAX_IMAGE_BYTES) {
                throw new BizException(ErrorCode.BAD_REQUEST, "Image cannot exceed 5MB");
            }
            return bytes;
        } catch (BizException ex) {
            throw ex;
        } catch (RestClientException | IllegalArgumentException ex) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Image URL cannot be checked");
        }
    }

    private boolean isAllowedImageUrl(String imageUrl) {
        URI imageUri;
        try {
            imageUri = URI.create(imageUrl);
        } catch (IllegalArgumentException ex) {
            return false;
        }
        String scheme = imageUri.getScheme();
        if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
            return false;
        }
        String cdnHost = host(ossCdnDomain);
        return cdnHost == null || cdnHost.equalsIgnoreCase(imageUri.getHost());
    }

    private static String host(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        try {
            return URI.create(url).getHost();
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static String filenameFromUrl(String imageUrl) {
        try {
            String path = URI.create(imageUrl).getPath();
            if (path == null || path.isBlank() || !path.contains("/")) {
                return "remote-image.jpg";
            }
            String filename = path.substring(path.lastIndexOf('/') + 1);
            return filename.isBlank() ? "remote-image.jpg" : filename;
        } catch (IllegalArgumentException ex) {
            return "remote-image.jpg";
        }
    }

    private synchronized String getAccessToken() {
        long now = System.currentTimeMillis();
        if (accessToken != null && now < accessTokenExpiresAt) {
            return accessToken;
        }
        String url = UriComponentsBuilder.fromHttpUrl(ACCESS_TOKEN_URL)
            .queryParam("grant_type", "client_credential")
            .queryParam("appid", appid)
            .queryParam("secret", secret)
            .toUriString();
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            Object token = response == null ? null : response.get("access_token");
            if (token == null || token.toString().isBlank()) {
                throw new BizException(ErrorCode.INTERNAL_ERROR, "WeChat access token is unavailable");
            }
            Object expiresIn = response.get("expires_in");
            long seconds = expiresIn == null ? 6000 : Long.parseLong(expiresIn.toString());
            this.accessToken = token.toString();
            this.accessTokenExpiresAt = now + Math.max(60, seconds - 300) * 1000;
            return this.accessToken;
        } catch (RestClientException | NumberFormatException ex) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "WeChat content safety token request failed");
        }
    }

    private void checkWechatResponse(String scene, Map<?, ?> response) {
        Object errCode = response == null ? null : response.get("errcode");
        if (errCode == null || "0".equals(errCode.toString())) {
            return;
        }
        if ("87014".equals(errCode.toString())) {
            throw new BizException(ErrorCode.CONTENT_BLOCKED, scene + " content did not pass safety check");
        }
        throw new BizException(ErrorCode.INTERNAL_ERROR, "WeChat content safety check failed: " + response.get("errmsg"));
    }

    private boolean shouldMock() {
        return mockEnabled
            || appid == null || appid.isBlank()
            || secret == null || secret.isBlank()
            || "your_secret".equals(secret);
    }

    private static final class NamedByteArrayResource extends ByteArrayResource {

        private final String filename;

        private NamedByteArrayResource(byte[] bytes, String filename) {
            super(bytes);
            this.filename = filename;
        }

        @Override
        public String getFilename() {
            return filename == null || filename.isBlank() ? "upload.jpg" : filename;
        }
    }
}
