package com.editingplatform.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UploadExceptionHandlerTest {

    private final UploadExceptionHandler handler = new UploadExceptionHandler();

    @Test
    void oversizedUploadReturns413WithHelpfulMessage() {
        MaxUploadSizeExceededException exception =
                new MaxUploadSizeExceededException(2L * 1024 * 1024 * 1024);

        ResponseEntity<Map<String, String>> response =
                handler.handleFileTooLarge(exception);

        assertEquals(HttpStatus.CONTENT_TOO_LARGE, response.getStatusCode());
        assertEquals("FILE_TOO_LARGE", response.getBody().get("error"));
        assertEquals(
                "The video exceeds the maximum allowed upload size of 2 GB.",
                response.getBody().get("message")
        );
    }

    @Test
    void invalidUploadReturns400WithHelpfulMessage() {
        ResponseStatusException exception =
                new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid file format");

        ResponseEntity<Map<String, String>> response =
                handler.handleUploadError(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("UPLOAD_FAILED", response.getBody().get("error"));
        assertEquals("Invalid file format", response.getBody().get("message"));
    }
}
