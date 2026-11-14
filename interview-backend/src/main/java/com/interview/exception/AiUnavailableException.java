package com.interview.exception;

/** The AI provider is temporarily overloaded and every fallback failed. */
public class AiUnavailableException extends RuntimeException {

    public AiUnavailableException(String message) {
        super(message);
    }
}
