package com.example.demo.exception;

import org.springframework.http.HttpStatus;

public class GitHubUnavailable extends GithubProxyException {
    public GitHubUnavailable(String name, Throwable cause) {
        super("GitHub is unavailable, cannot fetch repository: " + name, HttpStatus.SERVICE_UNAVAILABLE);
        initCause(cause);
    }
}
