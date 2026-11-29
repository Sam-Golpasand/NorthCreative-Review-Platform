package com.editingplatform.controller;

import com.editingplatform.dtos.NoteDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.editingplatform.security.CurrentUser;

import java.util.List;
import java.util.UUID;

import com.editingplatform.service.NoteService;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/projects/{projectId}/versions/{versionNo}/notes")
public class NoteController {
    private final CurrentUser user;
    private final NoteService noteService;


    public NoteController(CurrentUser user, NoteService noteService) {
        this.user = user;
        this.noteService = noteService;
    }

    @PostMapping
    public ResponseEntity<String> createNote(
            @PathVariable UUID projectId,
            @PathVariable int versionNo,
            @RequestBody NoteDTO request) {

        noteService.createNote(projectId, versionNo, user.id(), request);

        return ResponseEntity.ok("Note received successfully");
    }

    @DeleteMapping("/{noteId}")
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

    @GetMapping
    public List<NoteDTO> getNotes(
            @PathVariable UUID projectId,
            @PathVariable int versionNo
    ) {
        return noteService.getNotes(projectId, versionNo);
    }
}