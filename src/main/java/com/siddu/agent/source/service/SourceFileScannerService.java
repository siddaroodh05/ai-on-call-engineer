package com.siddu.agent.source.service;

import com.siddu.agent.source.api.dto.ScannedFileResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

@Service
public class SourceFileScannerService {

    private static final Set<String> IGNORED_DIRECTORIES = Set.of(
            ".git",
            "target",
            "node_modules",
            "build",
            ".gradle",
            ".idea",
            "dist",
            "__pycache__",
            ".venv",
            "venv"
    );

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(
            "java",
            "py",
            "js",
            "jsx",
            "mjs",
            "cjs"
    );

    private static final Set<String> SUPPORTED_FILENAMES = Set.of(
            "pom.xml",
            "package.json",
            "package-lock.json",
            "requirements.txt",
            "pyproject.toml",
            "dockerfile",
            "docker-compose.yml",
            "docker-compose.yaml",
            "readme.md",
            ".gitignore"
    );

    private static final Set<String> SENSITIVE_EXTENSIONS = Set.of(
            "pem", "key", "p12", "pfx"
    );

    public List<ScannedFileResponse> scanRepository(Path repositoryPath)
            throws IOException {

        if (!Files.isDirectory(repositoryPath)) {
            throw new IllegalArgumentException(
                    "Repository directory does not exist"
            );
        }

        List<ScannedFileResponse> scannedFiles = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(repositoryPath)) {

            paths.filter(Files::isRegularFile)
                    .filter(path -> !shouldIgnoreDirectory(repositoryPath, path))
                    .filter(this::isNotSensitive)
                    .filter(this::isSupportedFile)
                    .forEach(path -> {
                        String fileName = path.getFileName()
                                .toString();

                        String extension = getExtension(fileName);

                        String relativePath = repositoryPath
                                .relativize(path)
                                .toString()
                                .replace('\\', '/');

                        scannedFiles.add(
                                new ScannedFileResponse(
                                        fileName,
                                        extension,
                                        relativePath
                                )
                        );
                    });
        }

        return scannedFiles;
    }

    private boolean shouldIgnoreDirectory(Path root, Path file) {

        Path relativePath = root.relativize(file);

        for (Path part : relativePath) {
            if (IGNORED_DIRECTORIES.contains(
                    part.toString().toLowerCase(Locale.ROOT))) {
                return true;
            }
        }

        return false;
    }

    private boolean isSupportedFile(Path file) {

        String fileName = file.getFileName()
                .toString()
                .toLowerCase(Locale.ROOT);

        if (SUPPORTED_FILENAMES.contains(fileName)) {
            return true;
        }

        if (fileName.startsWith("dockerfile.")) {
            return true;
        }

        String extension = getExtension(fileName);

        return SUPPORTED_EXTENSIONS.contains(extension);
    }

    private boolean isNotSensitive(Path file) {

        String fileName = file.getFileName()
                .toString()
                .toLowerCase(Locale.ROOT);

        if (fileName.equals(".env")
                || fileName.startsWith(".env.")
                || fileName.equals("credentials")
                || fileName.equals("secrets")) {
            return false;
        }

        return !SENSITIVE_EXTENSIONS.contains(getExtension(fileName));
    }

    private String getExtension(String fileName) {

        int lastDot = fileName.lastIndexOf('.');

        if (lastDot <= 0 || lastDot == fileName.length() - 1) {
            return "";
        }

        return fileName.substring(lastDot + 1)
                .toLowerCase(Locale.ROOT);
    }
}
