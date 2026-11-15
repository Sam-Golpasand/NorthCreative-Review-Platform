package com.editingplatform.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice(assignableTypes = VideoController.class)
public class UploadExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleFileTooLarge(
            MaxUploadSizeExceededException exception) {

        return ResponseEntity
                .status(HttpStatus.CONTENT_TOO_LARGE)
                .body(Map.of(
                        "error", "FILE_TOO_LARGE",
                        "message", "The video exceeds the maximum allowed upload size of 2 GB."
                ));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleUploadError(
            ResponseStatusException exception) {

        String message = exception.getReason();

        if (message == null) {
            message = "The video upload failed. Please try again.";
        }

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(Map.of(
                        "error", "UPLOAD_FAILED",
                        "message", message
                ));
    }
}
