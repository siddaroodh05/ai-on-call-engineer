package com.siddu.agent.common.api;

import java.time.LocalDateTime;

public record ErrorResponse (
        String path,
    String status,
    String message,
    LocalDateTime timestamp){
}
