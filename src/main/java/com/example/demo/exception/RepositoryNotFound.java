package com.example.demo.exception;

import org.springframework.http.HttpStatus;

public class RepositoryNotFound extends GithubProxyException {
    public RepositoryNotFound(String name) {
        super("Repository with name: " + name + " not found in local database", HttpStatus.NOT_FOUND);
    }
}
