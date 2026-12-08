package com.example.demo.client;

import com.example.demo.dto.GitHubRepository;
import com.example.demo.exception.GitHubUnavailable;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class GitHubFallback implements FallbackFactory<GitHubClient> {

    @Override
    public GitHubClient create(Throwable cause) {
        return new GitHubClient() {
            @Override
            public GitHubRepository getRepository(String owner, String repo) {
                if (cause instanceof FeignException.NotFound notFound) {
                    throw notFound;
                }
                log.warn("[Fallback] GitHub call failed for {}/{}", owner, repo, cause);
                throw new GitHubUnavailable(owner + "/" + repo, cause);
            }
        };
    }
}
