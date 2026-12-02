package com.siddu.agent.Dto.Responsedto;

import java.time.LocalDateTime;

public record ErrorResponse (
        String path,
    String status,
    String message,
    LocalDateTime timestamp){
}
