package com.siddu.agent.logs.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Service
public class LogStorageService {

    private final Path logFilePath =
            Path.of("./logs", "application-logs.jsonl");

    public void storeLog(String log) throws IOException {

        Files.createDirectories(logFilePath.getParent());

        Files.writeString(
                logFilePath,
                log + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }
}