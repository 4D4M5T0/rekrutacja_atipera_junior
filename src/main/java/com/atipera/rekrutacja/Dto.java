package com.atipera.rekrutacja;

import java.util.List;

record GitHubRepo(String name, GitHubOwner owner, boolean fork) {}
record GitHubOwner(String login) {}
record GitHubBranch(String name, GitHubCommit commit) {}
record GitHubCommit(String sha) {}

record UserRepoResponse(String repositoryName, String ownerLogin, List<BranchInfo> branches) {}
record BranchInfo(String branchName, String lastCommitSha) {}

record ErrorResponse(int status, String message) {}