package com.yahabibi.application.service;

import com.yahabibi.application.dto.command.ResolveLocationCommand;
import com.yahabibi.common.BizException;
import com.yahabibi.common.ErrorCode;
import com.yahabibi.infrastructure.external.AmapGateway;
import com.yahabibi.interfaces.vo.LocationResolveVO;
import com.yahabibi.interfaces.vo.LocationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LocationAppService {

    private final AmapGateway amapGateway;

    public LocationResolveVO resolve(ResolveLocationCommand command) {
        validate(command.latitude(), command.longitude());
        return amapGateway.reverseGeocode(command.latitude(), command.longitude(), command.source())
            .map(location -> new LocationResolveVO(location, true))
            .orElseGet(() -> new LocationResolveVO(fallback(command), false));
    }

    private static LocationVO fallback(ResolveLocationCommand command) {
        String source = command.source() == null || command.source().isBlank() ? "wechat_gps" : command.source();
        String name = firstNonBlank(command.name(), command.district(), command.city(), "");
        return new LocationVO(
            name,
            valueOrEmpty(command.city()),
            valueOrEmpty(command.district()),
            valueOrEmpty(command.province()),
            valueOrEmpty(command.address()),
            command.latitude(),
            command.longitude(),
            source,
            "fallback"
        );
    }

    private static void validate(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Invalid latitude or longitude");
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
