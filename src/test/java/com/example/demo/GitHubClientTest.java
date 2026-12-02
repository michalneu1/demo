package com.example.demo;

import com.example.demo.client.GitHubClient;
import com.example.demo.dto.GitHubRepository;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(@ConfigureWireMock(
        baseUrlProperties = "spring.cloud.openfeign.client.config.github.url"))
public class GitHubClientTest {

    @Autowired
    ObjectMapper mapper;
    @Autowired
    GitHubClient gitHubClient;

    @Test
    void getRepository_gitHubReturns200_mapsResponse() {
        Instant instant = Instant.now();
        GitHubRepository gitHubRepository = new GitHubRepository("Cat","","",3,instant);
        stubFor(get("/repos/octocat/Hello-World")
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(mapper.writeValueAsString(gitHubRepository))));

        GitHubRepository result = gitHubClient.getRepository("octocat", "Hello-World");

        assertThat(result).isEqualTo(gitHubRepository);
    }

    @Test
    void getRepository_twoFailuresThenSuccess_retriesAndReturns() {
        String url = "/repos/octocat/Hello-World";
        stubFor(get(url).inScenario("retry")
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second"));

        stubFor(get(url).inScenario("retry")
                .whenScenarioStateIs("second")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("ok"));

        stubFor(get(url).inScenario("retry")
                .whenScenarioStateIs("ok")
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("github-repository.json")));

        GitHubRepository result = gitHubClient.getRepository("octocat", "Hello-World");

        assertThat(result.fullName()).isEqualTo("octocat/Hello-World");
        verify(3, getRequestedFor(urlEqualTo(url)));
    }


}
