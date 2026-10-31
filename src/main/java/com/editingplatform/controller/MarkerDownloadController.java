package com.editingplatform.controller;

import java.util.UUID;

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
    public byte[] getMarkers(@PathVariable UUID projectId, @PathVariable UUID versionId) {
        
        byte[] edlFile = markerDownloadService.downloadMarkers(UUID.randomUUID(), UUID.randomUUID());

        return edlFile;
    }
    
    @GetMapping("exportTest")
        public byte[] getMarkers() {
    
            byte[] edlFile = markerDownloadService.downloadMarkers(UUID.randomUUID(), UUID.randomUUID());

            return edlFile;
        }
}
