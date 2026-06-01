package com.collabcode.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ExecutionResult {

    private String stdout;
    private String stderr;
    private int exitCode;
    private long executionTimeMs;
    private boolean timedOut;
    private String error;

    public static ExecutionResult timeout(int seconds) {
        return ExecutionResult.builder()
                .timedOut(true)
                .exitCode(-1)
                .stderr("Execution timed out after " + seconds + " seconds.")
                .build();
    }

    public static ExecutionResult unsupported(String language) {
        return ExecutionResult.builder()
                .exitCode(-1)
                .error("Language not supported for execution: " + language)
                .build();
    }

    public static ExecutionResult systemError(String message) {
        return ExecutionResult.builder()
                .exitCode(-1)
                .error("Execution failed: " + message)
                .build();
    }
}
