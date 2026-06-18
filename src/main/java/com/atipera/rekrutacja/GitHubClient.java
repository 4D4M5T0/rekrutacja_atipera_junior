package com.atipera.rekrutacja;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
class GitHubClient {

    private final RestClient restClient;

    GitHubClient(@Value("${github.api.url:https://api.github.com}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    List<GitHubRepo> fetchUserRepos(String username) {
        List<GitHubRepo> repos = restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return repos != null ? repos : List.of();
    }

    List<GitHubBranch> fetchRepoBranches(String username, String repoName) {
        List<GitHubBranch> branches = restClient.get()
                .uri("/repos/{username}/{repo}/branches", username, repoName)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return branches != null ? branches : List.of();
    }
}