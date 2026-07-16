package com.cpshalom.cpshalom.exception;

import org.springframework.http.HttpStatus;

public class InternalServerException extends HttpException {
    public InternalServerException(String message) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }
}

