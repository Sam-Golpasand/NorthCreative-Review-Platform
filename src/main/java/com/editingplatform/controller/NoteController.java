package com.editingplatform.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.editingplatform.dtos.NoteDTO;
import com.editingplatform.service.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("api")
@CrossOrigin(origins = "http://localhost:5173")

public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/projects/{projectId}/versions/{versionId}/markers/download")
    public ResponseEntity<byte[]> downloadNotes(@PathVariable UUID projectId, @PathVariable int versionId) {

        byte[] xmlFile = noteService.downloadNotes(projectId, versionId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_XML)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"notes.fcpxml\"")
                .body(xmlFile);
    }

    @PostMapping(
            value = "/projects/{projectId}/versions/{versionId}/markers/import",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Integer>> importNotes(@PathVariable UUID projectId,
                                                            @PathVariable int versionId,
                                                            @RequestParam("file") MultipartFile file) {

        int imported = noteService.importNotes(projectId, versionId, file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("imported", imported));
    }

    @GetMapping("/projects/{projectId}/versions/{versionId}/notes/published")
    public List<NoteDTO> getPublished(@PathVariable UUID projectId, @PathVariable int versionId) {
        return noteService.getPublishedNotes(projectId, versionId);
    }

    @GetMapping("/projects/{projectId}/versions/{versionId}/notes/unpublished")
    public List<NoteDTO> getUnpublished(@PathVariable UUID projectId, @PathVariable int versionId) {
        return noteService.getUnpublishedNotes(projectId, versionId);
    }

    @PostMapping("/projects/{projectId}/versions/{versionId}/notes/submit")
    public Map<String, Integer> submit(@PathVariable UUID projectId, @PathVariable int versionId) {
        return Map.of("submitted", noteService.submitNotes(projectId, versionId));
    }
}
