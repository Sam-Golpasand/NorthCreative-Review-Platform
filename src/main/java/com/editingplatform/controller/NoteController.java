package com.editingplatform.controller;

import com.editingplatform.dtos.NoteDTO;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.editingplatform.service.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.editingplatform.security.CurrentUser;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/projects/{projectId}/versions/{versionNo}")
public class NoteController {
    private final CurrentUser user;
    private final NoteService noteService;


    public NoteController(CurrentUser user, NoteService noteService) {
        this.user = user;
        this.noteService = noteService;
    }

    @PostMapping("/notes")
    public ResponseEntity<String> createNote(
            @PathVariable UUID projectId,
            @PathVariable int versionNo,
            @RequestBody NoteDTO request) {

        noteService.createNote(projectId, versionNo, user.id(), request);

        return ResponseEntity.ok("Note received successfully");
    }

    @DeleteMapping("/notes/{noteId}")
    public ResponseEntity<Void> deleteNote(
            @PathVariable UUID projectId,
            @PathVariable int versionNo,
            @PathVariable UUID noteId
    ) {

        noteService.deleteNote(
                projectId,
                versionNo,
                user.id(),
                noteId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/notes/{noteId}/publish")
    public void publishNote(
            @PathVariable UUID projectId,
            @PathVariable int versionNo,
            @PathVariable UUID noteId
    ) {
        noteService.publishNote(
                projectId,
                versionNo,
                user.id(),
                noteId
        );
    }

    @GetMapping("/notes")
    public List<NoteDTO> getNotes(
            @PathVariable UUID projectId,
            @PathVariable int versionNo
    ) {
        return noteService.getNotes(projectId, versionNo);
    }

    @GetMapping("/markers/download")
    public ResponseEntity<byte[]> downloadNotes(@PathVariable UUID projectId, @PathVariable int versionNo) {

        byte[] xmlFile = noteService.downloadNotes(projectId, versionNo);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_XML)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"notes.fcpxml\"")
                .body(xmlFile);
    }

    @PostMapping(
            value = "/markers/import",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Integer>> importNotes(@PathVariable UUID projectId,
                                                            @PathVariable int versionNo,
                                                            @RequestParam("file") MultipartFile file) {

        int imported = noteService.importNotes(projectId, versionNo, file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("imported", imported));
    }

    @GetMapping("/notes/published")
    public List<NoteDTO> getPublished(@PathVariable UUID projectId, @PathVariable int versionNo) {
        return noteService.getPublishedNotes(projectId, versionNo);
    }

    @GetMapping("/notes/unpublished")
    public List<NoteDTO> getUnpublished(@PathVariable UUID projectId, @PathVariable int versionNo) {
        return noteService.getUnpublishedNotes(projectId, versionNo);
    }

    @PostMapping("/notes/submit")
    public Map<String, Integer> submit(@PathVariable UUID projectId, @PathVariable int versionNo) {
        return Map.of("submitted", noteService.submitNotes(projectId, versionNo));
    }


}
