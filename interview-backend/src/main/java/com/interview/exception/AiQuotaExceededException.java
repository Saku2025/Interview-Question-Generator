package com.interview.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
public class AiQuotaExceededException extends RuntimeException {

    private final int retryAfterSeconds;

    public AiQuotaExceededException(String message, int retryAfterSeconds) {
        super(message);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    // ✅ THIS WAS MISSING
    public int getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
