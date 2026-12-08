package com.example.demo.controller;

import com.example.demo.dto.RepositoryDetails;
import com.example.demo.service.RepoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RepoController {
    private final RepoService service;

    @GetMapping("/repositories/{owner}/{repo}")
    public RepositoryDetails getRepo(@PathVariable("owner") String owner, @PathVariable("repo") String repo) {
        return service.getRepo(owner, repo);
    }

    @GetMapping("/local/repositories/{owner}/{repo}")
    public RepositoryDetails getLocalRepo(@PathVariable("owner") String owner, @PathVariable("repo") String repo) {
        return service.getLocalRepo(owner, repo);
    }

    @PostMapping("/repositories/{owner}/{repo}")
    public RepositoryDetails createRepo(@PathVariable("owner") String owner, @PathVariable("repo") String repo) {
        return service.createRepo(owner, repo);
    }
}
