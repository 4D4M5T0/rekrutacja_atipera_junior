package com.atipera.rekrutacja;

import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@WireMockTest(httpPort = 8089)
public class GitHubControllerTest {

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api.url", () -> "http://localhost:8089");
    }

    @Test
    public void shouldReturnUserNotFoundWhenGitHubReturns404() {
        stubFor(get(urlEqualTo("/users/not-existing-user/repos"))
                .willReturn(aResponse()
                        .withStatus(404)));

        RestClient client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        HttpClientErrorException exception = assertThrows(HttpClientErrorException.class, () -> {
            client.get()
                    .uri("/api/github/not-existing-user")
                    .retrieve()
                    .toBodilessEntity();
        });

        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        String responseBody = exception.getResponseBodyAsString();
        assertThat(responseBody).contains("\"status\":404");
        assertThat(responseBody).contains("\"message\":\"User not found\"");
    }
}