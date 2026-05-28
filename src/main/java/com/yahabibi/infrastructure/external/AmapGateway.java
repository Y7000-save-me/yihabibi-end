package com.yahabibi.infrastructure.external;

import com.yahabibi.interfaces.vo.LocationVO;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class AmapGateway {

    private final String amapKey;
    private final RestTemplate restTemplate = new RestTemplate();

    public AmapGateway(@Value("${amap.key:}") String amapKey) {
        this.amapKey = amapKey;
    }

    public Optional<LocationVO> reverseGeocode(double latitude, double longitude, String source) {
        if (amapKey == null || amapKey.isBlank() || "your_amap_key".equals(amapKey)) {
            return Optional.empty();
        }
        String url = UriComponentsBuilder.fromHttpUrl("https://restapi.amap.com/v3/geocode/regeo")
            .queryParam("key", amapKey)
            .queryParam("location", longitude + "," + latitude)
            .queryParam("extensions", "base")
            .toUriString();
        try {
            Map<?, ?> response = restTemplate.getForObject(url, Map.class);
            Map<?, ?> regeocode = map(response == null ? null : response.get("regeocode"));
            Map<?, ?> component = map(regeocode == null ? null : regeocode.get("addressComponent"));
            if (regeocode == null || component == null) {
                return Optional.empty();
            }
            String district = string(component.get("district"));
            return Optional.of(new LocationVO(
                district,
                string(component.get("city")),
                district,
                string(component.get("province")),
                string(regeocode.get("formatted_address")),
                latitude,
                longitude,
                source == null || source.isBlank() ? "wechat_gps" : source,
                "amap"
            ));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private static Map<?, ?> map(Object value) {
        return value instanceof Map<?, ?> map ? map : null;
    }

    private static String string(Object value) {
        return value == null ? "" : value.toString();
    }
}
