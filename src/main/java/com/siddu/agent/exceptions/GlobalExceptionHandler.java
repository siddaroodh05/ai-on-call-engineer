package com.siddu.agent.exceptions;

import com.siddu.agent.Dto.Responsedto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailExistException.class)
    public ResponseEntity<ErrorResponse> handleEmailExistException(EmailExistException ex, HttpServletRequest request) {
        return  ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new  com.siddu.agent.Dto.Responsedto.ErrorResponse(
                        request.getRequestURI(),
                        HttpStatus.BAD_REQUEST.name(),
                        ex.getMessage(),
                        LocalDateTime.now()));
    }

    @ExceptionHandler(EmailNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEmailNotFoundException(EmailNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(request.getRequestURI(),
                        HttpStatus.NOT_FOUND.name(),
                        ex.getMessage(),
                        LocalDateTime.now()));
    }

    @ExceptionHandler(InstallationFoundExeption.class)
    public ResponseEntity<ErrorResponse> handleInstallationFoundExeption(InstallationFoundExeption ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new  com.siddu.agent.Dto.Responsedto.ErrorResponse(request.getRequestURI(),
                HttpStatus.BAD_REQUEST.name(),
                ex.getMessage(),
                LocalDateTime.now()));
    }

    @ExceptionHandler(StateExpireException.class)
    public ResponseEntity<ErrorResponse> handleStateExpireException(StateExpireException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body(new  com.siddu.agent.Dto.Responsedto.ErrorResponse(request.getRequestURI(),
                HttpStatus.REQUEST_TIMEOUT.name(),
                ex.getMessage(),
                LocalDateTime.now()));
    }


}
