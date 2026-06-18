package com.atipera.rekrutacja;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
class GitHubService {

    private final GitHubClient gitHubClient;

    GitHubService(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
    }

    List<UserRepoResponse> getUserRepositories(String username) {
        try {
            return gitHubClient.fetchUserRepos(username).stream()
                    .filter(repo -> !repo.fork())
                    .map(repo -> new UserRepoResponse(
                            repo.name(),
                            repo.owner().login(),
                            getBranches(username, repo.name())
                    ))
                    .toList();

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
    }

    private List<BranchInfo> getBranches(String username, String repoName) {
        return gitHubClient.fetchRepoBranches(username, repoName).stream()
                .map(b -> new BranchInfo(b.name(), b.commit().sha()))
                .toList();
    }
}