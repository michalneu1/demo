package com.example.demo.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class DemoException extends RuntimeException {
    private final HttpStatus status;

    public DemoException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
