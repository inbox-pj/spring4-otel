package org.cardconnect.otel.controller;

import io.micrometer.core.annotation.Timed;
import io.micrometer.observation.annotation.ObservationKeyValue;
import io.micrometer.observation.annotation.Observed;
import lombok.extern.slf4j.Slf4j;
import org.cardconnect.otel.dto.User;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/otel/v1")
@Slf4j
public class OtelController {
    private final WebClient webClient;
    private final AsyncTaskExecutor asyncTaskExecutor;

    public OtelController(WebClient webClient, @Qualifier("applicationTaskExecutor") AsyncTaskExecutor asyncTaskExecutor) {
        this.webClient = webClient;
        this.asyncTaskExecutor = asyncTaskExecutor;
    }

    /**
     * Synchronous REST endpoint that returns a greeting message.
     *
     * @return greeting message
     */
    @GetMapping("/greet")
    @Observed(name = "greet-count")
    public String greet() {
        log.info("Received greet request");
        return "Hello from sync endpoint!";
    }

    /**
     * Asynchronous REST endpoint that returns a greeting message.
     *
     * @return CompletableFuture with greeting message
     */
    @Async
    @GetMapping("/async-greet")
    @Observed(name = "async-greet-endpoint")
    public CompletableFuture<String> asyncGreet() {
        log.info("Executing async task in thread: {}", Thread.currentThread().getName());
        return asyncTaskExecutor.submitCompletable(() -> "Hello from async endpoint!");
    }

    /**
     * Asynchronous REST endpoint to fetch a GitHub user by login.
     *
     * @param user GitHub username
     * @return CompletableFuture with User details
     */
    @Async
    @GetMapping("/user/{user}")
    @Observed(name = "find-user-endpoint")
    public CompletableFuture<User> findUser(@PathVariable @ObservationKeyValue("user.name") String user) {
        log.info("Looking up {}", user);
        return asyncTaskExecutor.submitCompletable(() -> fetchUserFromGitHub(user));
    }

    @Timed(value = "github.user.fetch.time", description = "Time taken to fetch user from GitHub")
    private User fetchUserFromGitHub(String username) {
        return webClient.get()
                .uri("https://api.github.com/users/{username}", username)
                .retrieve()
                .bodyToMono(User.class)
                .block();
    }
}
