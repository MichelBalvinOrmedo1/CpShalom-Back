package com.cpshalom.cpshalom.exception;

import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;

public class HttpException extends RuntimeException {

    @NonNull
    private final HttpStatus status;

    public HttpException(@NonNull HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    @NonNull
    public HttpStatus getStatus() {
        return status;
    }
}

