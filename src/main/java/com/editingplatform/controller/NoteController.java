package com.editingplatform.controller;

import com.editingplatform.dtos.NoteDTO;
import com.editingplatform.model.Status;
import com.editingplatform.model.User;
import com.editingplatform.model.Video;
import com.editingplatform.repository.NoteRepository;
import com.editingplatform.repository.UserRepository;
import com.editingplatform.repository.VideoRepository;
import com.editingplatform.security.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.editingplatform.model.Note;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/projects/{projectId}/versions/{versionNo}/notes")
public class NoteController {
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final CurrentUser currentUser;
    private final VideoRepository videoRepository;

    public NoteController(NoteRepository noteRepository, UserRepository userRepository, CurrentUser currentUser, VideoRepository videoRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.currentUser = currentUser;
        this.videoRepository = videoRepository;
    }

    @PostMapping
    public ResponseEntity<String> createNote(
            @PathVariable UUID projectId,
            @PathVariable int versionNo,
            @RequestBody NoteDTO request
    ) {
        Note note = new Note();

        User author = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Video video = videoRepository
                .findByProject_IdAndVersionNo(projectId, versionNo)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        note.setVideo(video);
        note.setStatus(Status.ACTIVE);
        note.setComment(request.comment());
        note.setColor(request.color());
        note.setTimeStamp(Math.round(request.timeStamp() * 1000));
        note.setUser(author);

        noteRepository.save(note);
        System.out.println(note.getComment()); // <-- temporary test
        return ResponseEntity.ok("Note received successfully");
    }

    @GetMapping
    public List<NoteDTO> getNotes(
            @PathVariable UUID projectId,
            @PathVariable int versionNo
    ) {

        return noteRepository
                .findExportableNotes(projectId, versionNo, Status.ACTIVE)
                .stream()
                .map(note -> new NoteDTO(
                        note.getComment(),
                        note.getTimeStamp(),
                        note.getColor()
                ))
                .toList();
    }
}