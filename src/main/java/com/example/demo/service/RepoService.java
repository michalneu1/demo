package com.example.demo.service;

import com.example.demo.client.GitHubClient;
import com.example.demo.dto.GitHubRepository;
import com.example.demo.dto.RepositoryDetails;
import com.example.demo.exception.RepositoryAlreadyExist;
import com.example.demo.exception.RepositoryNotFound;
import com.example.demo.mapper.RepositoryMapper;
import com.example.demo.repository.RepositoryEntity;
import com.example.demo.repository.RepositoryJpa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RepoService {
    private final GitHubClient client;
    private final RepositoryMapper mapper;
    private final RepositoryJpa repositoryJpa;

    public RepositoryDetails getRepo(String owner, String repository) {
        return mapper.toDetails(client.getRepository(owner, repository));
    }

    public RepositoryDetails createRepo(String owner, String repository) {
        GitHubRepository gitHubRepository = client.getRepository(owner, repository);
        if (repositoryJpa.existsByFullName(gitHubRepository.fullName())) {
            throw new RepositoryAlreadyExist(gitHubRepository.fullName());
        }
        RepositoryEntity repositoryEntity = mapper.toEntity(gitHubRepository);
        return mapper.toDetails(repositoryJpa.save(repositoryEntity));
    }

    public RepositoryDetails getLocalRepo(String owner, String repository) {
        String fullName = owner + "/" + repository;
        return repositoryJpa.findByFullName(fullName)
                .map(mapper::toDetails)
                .orElseThrow(() -> new RepositoryNotFound(fullName));
    }

    public void deleteRepo(String owner, String repository) {
        String fullName = owner + "/" + repository;
        RepositoryEntity entity = repositoryJpa.findByFullName(fullName)
                .orElseThrow(() -> new RepositoryNotFound(fullName));
        repositoryJpa.delete(entity);
    }
}
