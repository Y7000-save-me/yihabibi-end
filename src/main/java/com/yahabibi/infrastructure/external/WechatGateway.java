package com.yahabibi.infrastructure.external;

import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
public class WechatGateway {

    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    @Value("${wechat.appid}")
    private String appid;

    @Value("${wechat.secret}")
    private String secret;

    @Value("${wechat.mock-enabled:false}")
    private boolean mockEnabled;

    private final RestTemplate restTemplate = new RestTemplate();

    public String code2openid(String code) {
        if (code == null || code.isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "微信登录 code 不能为空");
        }
        if (mockEnabled) {
            return "dev-openid-" + code.trim();
        }

        String url = UriComponentsBuilder.fromHttpUrl(CODE2SESSION_URL)
            .queryParam("appid", appid)
            .queryParam("secret", secret)
            .queryParam("js_code", code)
            .queryParam("grant_type", "authorization_code")
            .toUriString();
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response == null) {
                throw new BizException(ErrorCode.INTERNAL_ERROR, "微信登录服务无响应");
            }
            Object errCode = response.get("errcode");
            if (errCode != null && !"0".equals(errCode.toString())) {
                throw new BizException(ErrorCode.BAD_REQUEST, "微信登录失败: " + response.get("errmsg"));
            }
            Object openid = response.get("openid");
            if (openid == null || openid.toString().isBlank()) {
                throw new BizException(ErrorCode.BAD_REQUEST, "微信登录失败: 未返回 openid");
            }
            return openid.toString();
        } catch (RestClientException ex) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, "微信登录服务调用失败");
        }
    }
}
