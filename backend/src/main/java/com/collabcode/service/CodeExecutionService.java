package com.collabcode.service;

import com.collabcode.dto.ExecutionRequest;
import com.collabcode.dto.ExecutionResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Runs untrusted code inside isolated Docker containers via the host Docker daemon.
 *
 * Security model:
 *   --network=none   — no outbound network
 *   --memory=128m    — hard memory cap
 *   --cpus=0.5       — CPU throttle
 *   --pids-limit=64  — no fork bombs
 *   --rm             — auto-remove after exit
 *
 * Code is piped via stdin so no host filesystem mounting is required.
 * The container writes it to a temp file and executes it.
 */
@Slf4j
@Service
public class CodeExecutionService {

    private record LanguageRunner(String image, String shellCommand) {}

    private static final Map<String, LanguageRunner> RUNNERS = Map.of(
        "python",     new LanguageRunner("python:3.11-alpine",
                          "cat > /tmp/main.py  && python  /tmp/main.py"),
        "javascript", new LanguageRunner("node:20-alpine",
                          "cat > /tmp/main.js  && node    /tmp/main.js"),
        "typescript", new LanguageRunner("node:20-alpine",
                          "cat > /tmp/main.ts  && npx --yes ts-node /tmp/main.ts"),
        "java",       new LanguageRunner("openjdk:21-slim",
                          "cat > /tmp/Main.java && javac /tmp/Main.java -d /tmp && java -cp /tmp Main"),
        "go",         new LanguageRunner("golang:1.22-alpine",
                          "cat > /tmp/main.go  && go run /tmp/main.go"),
        "cpp",        new LanguageRunner("gcc:14",
                          "cat > /tmp/main.cpp && g++ -O2 -o /tmp/prog /tmp/main.cpp && /tmp/prog"),
        "c",          new LanguageRunner("gcc:14",
                          "cat > /tmp/main.c   && gcc -O2 -o /tmp/prog /tmp/main.c   && /tmp/prog")
    );

    @Value("${execution.timeout-seconds:15}")
    private int timeoutSeconds;

    @Value("${execution.max-output-bytes:102400}")
    private int maxOutputBytes;

    public ExecutionResult execute(ExecutionRequest request) {
        String lang = request.getLanguage().toLowerCase();
        LanguageRunner runner = RUNNERS.get(lang);
        if (runner == null) {
            return ExecutionResult.unsupported(request.getLanguage());
        }

        List<String> cmd = List.of(
                "docker", "run", "--rm", "-i",
                "--memory=128m",
                "--cpus=0.5",
                "--network=none",
                "--pids-limit=64",
                runner.image(),
                "sh", "-c", runner.shellCommand()
        );

        log.debug("Executing {} in {}", lang, runner.image());
        long startMs = System.currentTimeMillis();

        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            Process process = pb.start();

            // Write code to stdin asynchronously to avoid blocking if the container is slow to start
            CompletableFuture.runAsync(() -> {
                try (OutputStream os = process.getOutputStream()) {
                    os.write(request.getCode().getBytes(StandardCharsets.UTF_8));
                } catch (IOException ignored) {}
            });

            // Read stdout and stderr concurrently — prevents buffer deadlock
            CompletableFuture<String> stdoutFuture = CompletableFuture.supplyAsync(
                    () -> readCapped(process.getInputStream()));
            CompletableFuture<String> stderrFuture = CompletableFuture.supplyAsync(
                    () -> readCapped(process.getErrorStream()));

            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);

            if (!finished) {
                process.destroyForcibly();
                log.warn("Execution timed out after {}s for language {}", timeoutSeconds, lang);
                return ExecutionResult.timeout(timeoutSeconds);
            }

            long durationMs = System.currentTimeMillis() - startMs;
            String stdout = stdoutFuture.get(2, TimeUnit.SECONDS);
            String stderr = stderrFuture.get(2, TimeUnit.SECONDS);

            log.debug("Execution finished in {}ms, exit={}", durationMs, process.exitValue());

            return ExecutionResult.builder()
                    .stdout(stdout)
                    .stderr(stderr)
                    .exitCode(process.exitValue())
                    .executionTimeMs(durationMs)
                    .timedOut(false)
                    .build();

        } catch (Exception e) {
            log.error("Code execution failed for language {}", lang, e);
            return ExecutionResult.systemError(e.getMessage());
        }
    }

    public List<String> supportedLanguages() {
        return RUNNERS.keySet().stream().sorted().toList();
    }

    private String readCapped(InputStream is) {
        try {
            byte[] bytes = is.readNBytes(maxOutputBytes);
            String output = new String(bytes, StandardCharsets.UTF_8);
            // If we hit the cap, signal truncation
            if (bytes.length == maxOutputBytes) {
                output += "\n[output truncated at " + maxOutputBytes / 1024 + " KB]";
            }
            return output;
        } catch (IOException e) {
            return "";
        }
    }
}
