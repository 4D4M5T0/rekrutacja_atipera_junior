package com.atipera.rekrutacja;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GitHubService {

    private final RestClient restClient;

    // Pobieramy adres URL z pliku konfiguracyjnego, domyślnie to api.github.com
    public GitHubService(@Value("${github.api.url:https://api.github.com}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public List<UserRepoResponse> getUserRepositories(String username) {
        try {
            List<GitHubRepo> repos = restClient.get()
                    .uri("/users/{username}/repos", username)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<GitHubRepo>>() {});

            if (repos == null) return List.of();

            return repos.stream()
                    .filter(repo -> !repo.fork())
                    .map(repo -> {
                        List<BranchInfo> branches = getRepoBranches(username, repo.name());
                        return new UserRepoResponse(repo.name(), repo.owner().login(), branches);
                    })
                    .collect(Collectors.toList());

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "GitHub API error");
        }
    }

    private List<BranchInfo> getRepoBranches(String username, String repoName) {
        try {
            List<GitHubBranch> branches = restClient.get()
                    .uri("/repos/{username}/{repo}/branches", username, repoName)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<GitHubBranch>>() {});

            if (branches == null) return List.of();

            return branches.stream()
                    .map(b -> new BranchInfo(b.name(), b.commit().sha()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return List.of();
        }
    }
}