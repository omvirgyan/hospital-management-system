package com.omvir.hospital.auth.service;

import com.omvir.hospital.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class AuthRateLimiter {
    private record Window(long minute, int count) {}
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final AtomicLong calls = new AtomicLong();
    private final Clock clock;

    public AuthRateLimiter(Clock clock) { this.clock = clock; }

    public void check(String action, String clientIp, String account) {
        long minute = clock.instant().getEpochSecond() / 60;
        String ip = clientIp == null ? "unknown" : clientIp;
        limit(action + ":ip:" + ip, minute, action.equals("login") ? 60 : 20);
        if (account != null) limit(action + ":account:" + ip + ":" + account.trim().toLowerCase(Locale.ROOT), minute, 10);
        if (calls.incrementAndGet() % 256 == 0) windows.entrySet().removeIf(e -> e.getValue().minute() < minute - 1);
    }

    private void limit(String key, long minute, int maximum) {
        Window current = windows.compute(key, (ignored, old) ->
                old == null || old.minute() != minute ? new Window(minute, 1) : new Window(minute, old.count() + 1));
        if (current.count() > maximum)
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMITED", "Too many authentication requests; retry shortly");
    }
}
