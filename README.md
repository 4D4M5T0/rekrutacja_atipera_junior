# GitHub Proxy API

A simple REST API that proxies GitHub's API to list a user's non-fork repositories along with their branches and latest commit SHAs.

Built as a recruitment task for Atipera.

## Tech Stack

- Java 25
- Spring Boot 4
- Gradle (Kotlin DSL)
- WireMock (integration tests)

## How to Run

```bash
./gradlew bootRun
```

The app starts on port 8080.

## Endpoint

```
GET /api/github/{username}
```

Returns all non-fork repositories for the given GitHub user with branch names and last commit SHAs.

**Example response:**
```json
[
  {
    "repositoryName": "hello-world",
    "ownerLogin": "octocat",
    "branches": [
      {
        "branchName": "main",
        "lastCommitSha": "abc123def456"
      }
    ]
  }
]
```

**When the user doesn't exist (404):**
```json
{
  "status": 404,
  "message": "User not found"
}
```

## Running Tests

```bash
./gradlew test
```

Tests use WireMock to stub the GitHub API — no real network calls are made.