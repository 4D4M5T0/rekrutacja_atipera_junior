package com.atipera.rekrutacja;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class GitHubController {

    private final GitHubService gitHubService;

    public GitHubController(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    @GetMapping(value = "/github/{username}", produces = "application/json")
    public ResponseEntity<List<UserRepoResponse>> getUserRepos(@PathVariable String username) {
        List<UserRepoResponse> repos = gitHubService.getUserRepositories(username);
        return ResponseEntity.ok(repos);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResponseStatusException ex) {
        if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
            ErrorResponse error = new ErrorResponse(404, ex.getReason());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        ErrorResponse error = new ErrorResponse(500, "Internal Server Error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotAcceptable() {
        ErrorResponse error = new ErrorResponse(406, "Not Acceptable - Only application/json is supported");
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(error);
    }
}