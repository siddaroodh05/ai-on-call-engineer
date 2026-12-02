package com.siddu.agent.source.api.dto;

public record ScannedFileResponse(
        String fileName,
        String extension,
        String relativePath
) {}