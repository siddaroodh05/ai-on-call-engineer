package com.siddu.agent.investigation.tool;


import com.siddu.agent.source.service.SourceCodeService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.UUID;

public class SourceCodeTool {

    private final SourceCodeService sourceCodeService;
    private final UUID applicationId;

    public SourceCodeTool(
            SourceCodeService sourceCodeService,
            UUID applicationId
    ) {
        this.sourceCodeService = sourceCodeService;
        this.applicationId = applicationId;
    }

    @Tool(description = """
            Read a source code file from the current monitored application.
            Provide a repository-relative file path.
            Only indexed source files can be read.
            Use this tool to investigate runtime errors and verify hypotheses.
            """)
    public String readSourceFile(
            @ToolParam(description = "Repository-relative source file path")
            String filePath
    ) {
        try {
            return """
                    Source file: %s

                    %s
                    """.formatted(
                    filePath,
                    sourceCodeService.readSourceFile(applicationId, filePath)
            );


        } catch (Exception e) {
            return "Unable to read " + filePath + ": " + e.getMessage();
        }
    }
}