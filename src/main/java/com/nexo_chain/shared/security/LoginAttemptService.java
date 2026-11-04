package com.nexo_chain.shared.security;

import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(1);
    private static final int MAX_REQUESTS_PER_IP = 20;
    private static final Duration RATE_WINDOW = Duration.ofMinutes(1);

    private final Map<String, AttemptState> attempts = new ConcurrentHashMap<>();
    private final Map<String, RateState> rates = new ConcurrentHashMap<>();

    public void checkAllowed(String email, String ip) {
        String emailKey = normalize(email);
        String ipKey = normalize(ip);

        AttemptState attempt = attempts.get(emailKey);
        if (attempt != null && attempt.lockedUntil != null && Instant.now().isBefore(attempt.lockedUntil)) {
            throw new ApplicationException(ErrorMessage.TOO_MANY_LOGIN_ATTEMPTS, email);
        }

        RateState rate = rates.get(ipKey);
        if (rate != null && Instant.now().isBefore(rate.windowStart.plus(RATE_WINDOW))) {
            if (rate.count >= MAX_REQUESTS_PER_IP) {
                throw new ApplicationException(ErrorMessage.TOO_MANY_LOGIN_ATTEMPTS, ip);
            }
        }
    }

    public void recordFailure(String email, String ip) {
        String emailKey = normalize(email);
        String ipKey = normalize(ip);

        AttemptState attempt = attempts.computeIfAbsent(emailKey, k -> new AttemptState());
        attempt.failures++;
        if (attempt.failures >= MAX_ATTEMPTS) {
            attempt.lockedUntil = Instant.now().plus(LOCK_DURATION);
            attempt.failures = 0;
        }

        RateState rate = rates.computeIfAbsent(ipKey, k -> new RateState(Instant.now(), 0));
        if (Instant.now().isAfter(rate.windowStart.plus(RATE_WINDOW))) {
            rate.windowStart = Instant.now();
            rate.count = 0;
        }
        rate.count++;
    }

    public void recordSuccess(String email, String ip) {
        attempts.remove(normalize(email));
    }

    private String normalize(String value) {
        return value == null ? "unknown" : value.trim().toLowerCase();
    }

    private static final class AttemptState {
        int failures;
        Instant lockedUntil;
    }

    private static final class RateState {
        Instant windowStart;
        int count;

        RateState(Instant windowStart, int count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}
