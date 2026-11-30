package com.example.demo.service;

import com.example.demo.client.GitHubClient;
import com.example.demo.dto.GitHubRepository;
import com.example.demo.dto.RepositoryDetails;
import com.example.demo.exception.RepositoryAlreadyExist;
import com.example.demo.exception.RepositoryNotFound;
import com.example.demo.mapper.RepositoryMapper;
import com.example.demo.repository.RepositoryEntity;
import com.example.demo.repository.RepositoryJpa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepoServiceTest {

    private static final String OWNER = "octocat";
    private static final String REPO = "Hello-World";
    private static final String FULL_NAME = "octocat/Hello-World";
    private static final Instant CREATED_AT = Instant.parse("2011-01-26T19:01:12Z");

    @Mock
    private GitHubClient client;
    @Mock
    private RepositoryJpa repositoryJpa;

    private RepoService service;

    @BeforeEach
    void setUp() {
        service = new RepoService(client, Mappers.getMapper(RepositoryMapper.class), repositoryJpa);
    }

    @Test
    void getRepo_repositoryExistsOnGitHub_returnsDetailsWithoutTouchingDatabase() {
        when(client.getRepository(OWNER, REPO)).thenReturn(gitHubRepository());

        RepositoryDetails result = service.getRepo(OWNER, REPO);

        assertThat(result).isEqualTo(expectedDetails());
        verifyNoInteractions(repositoryJpa);
    }

    @Test
    void postRepo_repositoryNotSavedYet_savesEntityAndReturnsDetails() {
        when(client.getRepository(OWNER, REPO)).thenReturn(gitHubRepository());
        when(repositoryJpa.findByFullName(FULL_NAME)).thenReturn(Optional.empty());
        when(repositoryJpa.save(any(RepositoryEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RepositoryDetails result = service.postRepo(OWNER, REPO);

        ArgumentCaptor<RepositoryEntity> captor = ArgumentCaptor.forClass(RepositoryEntity.class);
        verify(repositoryJpa).save(captor.capture());
        RepositoryEntity saved = captor.getValue();
        assertThat(saved.getId()).isNull();
        assertThat(saved.getFullName()).isEqualTo(FULL_NAME);
        assertThat(saved.getDescription()).isEqualTo("My first repository");
        assertThat(saved.getCloneUrl()).isEqualTo("https://github.com/octocat/Hello-World.git");
        assertThat(saved.getStars()).isEqualTo(42);
        assertThat(saved.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(result).isEqualTo(expectedDetails());
    }

    @Test
    void postRepo_repositoryAlreadySaved_throwsConflictAndDoesNotSave() {
        when(client.getRepository(OWNER, REPO)).thenReturn(gitHubRepository());
        when(repositoryJpa.findByFullName(FULL_NAME)).thenReturn(Optional.of(entity()));

        assertThatThrownBy(() -> service.postRepo(OWNER, REPO))
                .isInstanceOf(RepositoryAlreadyExist.class)
                .hasMessageContaining(FULL_NAME)
                .extracting("status").isEqualTo(HttpStatus.CONFLICT);
        verify(repositoryJpa, never()).save(any());
    }

    @Test
    void getLocalRepo_repositorySaved_returnsDetailsWithoutCallingGitHub() {
        when(repositoryJpa.findByFullName(FULL_NAME)).thenReturn(Optional.of(entity()));

        RepositoryDetails result = service.getLocalRepo(OWNER, REPO);

        assertThat(result).isEqualTo(expectedDetails());
        verifyNoInteractions(client);
    }

    @Test
    void getLocalRepo_repositoryNotSaved_throwsNotFound() {
        when(repositoryJpa.findByFullName(FULL_NAME)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getLocalRepo(OWNER, REPO))
                .isInstanceOf(RepositoryNotFound.class)
                .hasMessageContaining(FULL_NAME)
                .extracting("status").isEqualTo(HttpStatus.NOT_FOUND);
    }

    private GitHubRepository gitHubRepository() {
        return new GitHubRepository(FULL_NAME, "My first repository",
                "https://github.com/octocat/Hello-World.git", 42, CREATED_AT);
    }

    private RepositoryDetails expectedDetails() {
        return new RepositoryDetails(FULL_NAME, "My first repository",
                "https://github.com/octocat/Hello-World.git", 42, CREATED_AT);
    }

    private RepositoryEntity entity() {
        RepositoryEntity entity = new RepositoryEntity();
        entity.setId(1L);
        entity.setFullName(FULL_NAME);
        entity.setDescription("My first repository");
        entity.setCloneUrl("https://github.com/octocat/Hello-World.git");
        entity.setStars(42);
        entity.setCreatedAt(CREATED_AT);
        return entity;
    }
}
