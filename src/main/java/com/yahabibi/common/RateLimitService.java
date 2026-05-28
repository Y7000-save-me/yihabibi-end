package com.yahabibi.common;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

@Component
public class RateLimitService {

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public void check(String key, int limit, Duration windowSize) {
        long now = System.currentTimeMillis();
        long windowStart = now - (now % windowSize.toMillis());
        Window window = windows.compute(key, (ignored, current) -> {
            if (current == null || current.windowStart != windowStart) {
                return new Window(windowStart, new AtomicInteger(1));
            }
            current.count.incrementAndGet();
            return current;
        });
        if (window.count.get() > limit) {
            throw new BizException(ErrorCode.RATE_LIMITED);
        }
    }

    private record Window(long windowStart, AtomicInteger count) {
    }
}
