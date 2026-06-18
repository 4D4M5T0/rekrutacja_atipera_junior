package com.atipera.rekrutacja;

import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@WireMockTest(httpPort = 8089)
class GitHubControllerTest {

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api.url", () -> "http://localhost:8089");
    }

    @Test
    void shouldReturnNonForkRepositoriesWithBranches() {
        stubFor(get(urlEqualTo("/users/octocat/repos"))
                .willReturn(okJson("""
                        [
                          { "name": "hello-world", "owner": { "login": "octocat" }, "fork": false },
                          { "name": "forked-repo", "owner": { "login": "octocat" }, "fork": true }
                        ]
                        """)));

        stubFor(get(urlEqualTo("/repos/octocat/hello-world/branches"))
                .willReturn(okJson("""
                        [
                          { "name": "main", "commit": { "sha": "abc123" } }
                        ]
                        """)));

        RestClient client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        String response = client.get()
                .uri("/api/github/octocat")
                .retrieve()
                .body(String.class);

        assertThat(response).contains("hello-world");
        assertThat(response).contains("octocat");
        assertThat(response).contains("main");
        assertThat(response).contains("abc123");
        assertThat(response).doesNotContain("forked-repo");
    }

    @Test
    void shouldReturn404WithErrorBodyWhenUserDoesNotExist() {
        stubFor(get(urlEqualTo("/users/not-existing-user/repos"))
                .willReturn(aResponse().withStatus(404)));

        RestClient client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        HttpClientErrorException exception = assertThrows(HttpClientErrorException.class, () ->
                client.get()
                        .uri("/api/github/not-existing-user")
                        .retrieve()
                        .toBodilessEntity()
        );

        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(exception.getResponseBodyAsString()).contains("\"status\":404");
        assertThat(exception.getResponseBodyAsString()).contains("\"message\":\"User not found\"");
    }
}