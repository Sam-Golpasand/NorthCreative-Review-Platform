package com.editingplatform.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import com.editingplatform.service.MarkerExportService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")

public class MarkerExportController {

    private final MarkerExportService markerExportService;

    public MarkerExportController(MarkerExportService markerExportService) {
        this.markerExportService = markerExportService;
    }
    
    @GetMapping("/projects/{projectId}/markers/export")
    public ResponseEntity<byte[]> getMarkers(@PathVariable String projectId) {

        // For testing purpese 
        // convert the test string into a byte array using UTF-8 encoding
        // TODO: Replace this with the actual .edl file generated (Sam)
        String content = "ths is a test markers";
        byte[] fileContent = content.getBytes(StandardCharsets.UTF_8);

        // Removes the file extension and invalid filename characters,
        // then replaces spaces with "_".
        String videoTitle = "Test video";
        String cleanTitle = videoTitle
            .replaceAll("\\.[^.]+$", "") // Removes the file extension
            .replaceAll("[\\\\/:*?\"<>|]", "") // Removes invalid filename characters
            .replaceAll("\\s+", "_"); // Replaces all whitespace with "_"   
        String fileName = cleanTitle + "_markers.edl";

        // Returns the .edl file as a downloadable HTTP response
        // Sets the filename, content type, and file content
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"" + fileName + "\"")
            .contentType(MediaType.TEXT_PLAIN)
            .body(fileContent);
    }
}
