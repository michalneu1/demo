package com.example.demo.exception;

import org.springframework.http.HttpStatus;

public class RepositoryAlreadyExist extends GithubProxyException {
    public RepositoryAlreadyExist(String name) {
        super("Repository with name: " + name + " already exists", HttpStatus.CONFLICT);
    }
}
