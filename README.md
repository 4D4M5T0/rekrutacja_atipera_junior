# Recruitment Task - GitHub Proxy API

A simple REST API proxy application built as a recruitment assignment for Atipera[cite: 1]. The application fetches data from the GitHub API, filters out fork repositories, and returns repository details including all branches and their latest commit SHAs[cite: 1, 3].

## Tech Stack
* **Java 25**[cite: 1, 8]
* **Spring Boot 4.0.6**[cite: 1, 9]
* **Gradle (Kotlin DSL)**[cite: 1]
* **WireMock** (for integration testing)[cite: 1, 6]

## Features
* Fetches GitHub repositories for a given username[cite: 3].
* Filters out repositories that are forks[cite: 1, 3].
* Lists all branches for each non-fork repository with the last commit SHA[cite: 3].
* Custom error handling for non-existing GitHub users (returns a standard JSON error with a 404 status)[cite: 1, 2, 3].
* Strict response format handling (returns 406 Not Acceptable if the client requests XML instead of JSON)[cite: 3].

---

## How to Run and Test via CMD (Command Prompt)

### 1. Prerequisites
Make sure you have Java 25 installed and configured in your system environment variables[cite: 1, 8].

### 2. Run the Application in CMD
To start the application server directly from the Windows Command Prompt:

1. Open the Start menu, type **cmd**, and press Enter.
2. Navigate to your project folder.
3. Run the application using the Gradle wrapper:
   ```gradlew bootRun```
   After a few seconds, the Spring Boot logo will appear, indicating that the server has started and is listening on port 8080. Keep this CMD window open.

### 3. Verify API Endpoint
While the application is running, you can test the endpoint using a web browser or Postman.
Send a GET request to the following URL (you can replace the username with any valid GitHub user):
http://localhost:8080/api/github/{username}
The application will return a clean JSON response with the filtered repository data.

### 4. Run Integration Tests in CMD
To run the full suite of integration tests powered by WireMock, open a new CMD window, navigate to the project directory, and execute:
    ```gradlew clean test```
Once completed, Gradle will output a BUILD SUCCESSFUL message indicating all tests passed.

### 5.Stop the Application
To stop the application and shut down the server completely, simply close the CMD window where the application is running by clicking the X button in the top right corner.