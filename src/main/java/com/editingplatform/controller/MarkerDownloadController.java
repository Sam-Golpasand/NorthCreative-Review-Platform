package com.editingplatform.controller;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import com.editingplatform.service.MarkerDownloadService;

@RestController
@RequestMapping("api")
@CrossOrigin(origins = "http://localhost:5173")

public class MarkerDownloadController {

    private final MarkerDownloadService markerDownloadService;

    public MarkerDownloadController(MarkerDownloadService markerDownloadService) {
        this.markerDownloadService = markerDownloadService;
    }
    
@GetMapping("/projects/{projectId}/versions/{versionId}/markers/download")
    public ResponseEntity<byte[]> getMarkers(@PathVariable UUID projectId, @PathVariable UUID versionId) {

        // TODO: Replace this with the actual .edl file generated (Sam)
        byte[] fileContent = markerDownloadService.downloadMarkers(projectId, versionId);

        // Removes the file extension and invalid filename characters,
        // then replaces spaces with "_".
        // TODO: Implement the video title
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
    
    @GetMapping("edlExport")
        public byte[] getMarkers() {
    
            byte[] edlFile = markerDownloadService.downloadMarkers(UUID.randomUUID(), UUID.randomUUID());

            System.out.print("Now we are sending " + edlFile);
    
            return edlFile;
        }
}
