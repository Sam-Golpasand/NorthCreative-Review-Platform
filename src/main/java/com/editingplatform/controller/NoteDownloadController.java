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

import com.editingplatform.service.NoteDownloadService;

@RestController
@RequestMapping("api")
@CrossOrigin(origins = "http://localhost:5173")

public class NoteDownloadController {

    private final NoteDownloadService noteDownloadService;

    public NoteDownloadController(NoteDownloadService noteDownloadService) {
        this.noteDownloadService = noteDownloadService;
    }
    
@GetMapping("/projects/{projectId}/versions/{versionId}/markers/download")
    public ResponseEntity<byte[]> downloadNotes(@PathVariable UUID projectId, @PathVariable int versionId) {
        
        byte[] xmlFile = noteDownloadService.downloadNotes(projectId, versionId);

        return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_XML)
        .header(
            HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=\"notes.fcpxml\"")
        .body(xmlFile);
    }
}
