package com.siddu.agent.Dto.Responsedto;

public record ScannedFileResponse(
        String fileName,
        String extension,
        String relativePath
) {}