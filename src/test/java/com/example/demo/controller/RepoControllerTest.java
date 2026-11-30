package com.example.demo.controller;

import com.example.demo.client.GitHubClient;
import com.example.demo.dto.GitHubRepository;
import com.example.demo.repository.RepositoryJpa;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RepoControllerTest {

    private static final String FULL_NAME = "octocat/Hello-World";
    private static final String CLONE_URL = "https://github.com/octocat/Hello-World.git";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private RepositoryJpa repositoryJpa;
    @MockitoBean
    private GitHubClient client;

    @BeforeEach
    void cleanDatabase() {
        repositoryJpa.deleteAll();
    }

    @Test
    void getRepo_repositoryExistsOnGitHub_returnsDetailsAndSavesNothing() throws Exception {
        when(client.getRepository("octocat", "Hello-World")).thenReturn(gitHubRepository());

        mockMvc.perform(get("/repositories/octocat/Hello-World"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value(FULL_NAME))
                .andExpect(jsonPath("$.description").value("My first repository"))
                .andExpect(jsonPath("$.cloneUrl").value(CLONE_URL))
                .andExpect(jsonPath("$.stars").value(42))
                .andExpect(jsonPath("$.createdAt").value("2011-01-26T19:01:12Z"));

        assertThat(repositoryJpa.count()).isZero();
    }

    @Test
    void getRepo_repositoryMissingOnGitHub_returns404() throws Exception {
        when(client.getRepository("octocat", "missing")).thenThrow(mock(FeignException.NotFound.class));

        mockMvc.perform(get("/repositories/octocat/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Repository not found"));
    }

    @Test
    void getRepo_gitHubFails_returns502() throws Exception {
        when(client.getRepository("octocat", "Hello-World"))
                .thenThrow(mock(FeignException.InternalServerError.class));

        mockMvc.perform(get("/repositories/octocat/Hello-World"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.detail").value("GitHub is unavailable"));
    }

    @Test
    void postRepo_repositoryNotSavedYet_savesItAndReturnsDetails() throws Exception {
        when(client.getRepository("octocat", "Hello-World")).thenReturn(gitHubRepository());

        mockMvc.perform(post("/repositories/octocat/Hello-World"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value(FULL_NAME))
                .andExpect(jsonPath("$.stars").value(42));

        assertThat(repositoryJpa.findByFullName(FULL_NAME)).isPresent();
    }

    @Test
    void postRepo_repositoryAlreadySaved_returns409AndKeepsSingleRow() throws Exception {
        when(client.getRepository("octocat", "Hello-World")).thenReturn(gitHubRepository());
        mockMvc.perform(post("/repositories/octocat/Hello-World")).andExpect(status().isOk());

        mockMvc.perform(post("/repositories/octocat/Hello-World"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Repository with name: " + FULL_NAME + " already exists"));

        assertThat(repositoryJpa.count()).isEqualTo(1);
    }

    @Test
    void postRepo_repositoryMissingOnGitHub_returns404AndSavesNothing() throws Exception {
        when(client.getRepository("octocat", "missing")).thenThrow(mock(FeignException.NotFound.class));

        mockMvc.perform(post("/repositories/octocat/missing"))
                .andExpect(status().isNotFound());

        assertThat(repositoryJpa.count()).isZero();
    }

    @Test
    void getLocalRepo_repositorySaved_returnsDetailsFromDatabase() throws Exception {
        when(client.getRepository("octocat", "Hello-World")).thenReturn(gitHubRepository());
        mockMvc.perform(post("/repositories/octocat/Hello-World")).andExpect(status().isOk());

        mockMvc.perform(get("/local/repositories/octocat/Hello-World"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value(FULL_NAME))
                .andExpect(jsonPath("$.description").value("My first repository"))
                .andExpect(jsonPath("$.cloneUrl").value(CLONE_URL))
                .andExpect(jsonPath("$.stars").value(42))
                .andExpect(jsonPath("$.createdAt").value("2011-01-26T19:01:12Z"));
    }

    @Test
    void getLocalRepo_repositoryNotSaved_returns404WithoutCallingGitHub() throws Exception {
        mockMvc.perform(get("/local/repositories/octocat/Hello-World"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("Repository with name: octocat/Hello-World not found in local database"));

        verifyNoInteractions(client);
    }

    @Test
    void unsupportedMethod_returns405() throws Exception {
        mockMvc.perform(delete("/repositories/octocat/Hello-World"))
                .andExpect(status().isMethodNotAllowed());
    }

    private GitHubRepository gitHubRepository() {
        return new GitHubRepository(FULL_NAME, "My first repository",
                CLONE_URL, 42, Instant.parse("2011-01-26T19:01:12Z"));
    }
}
