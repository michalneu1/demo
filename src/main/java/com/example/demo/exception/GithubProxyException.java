package com.example.demo.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class GithubProxyException extends RuntimeException {
    private final HttpStatus status;

    public GithubProxyException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
