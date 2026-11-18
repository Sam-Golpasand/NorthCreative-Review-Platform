package com.editingplatform.controller;

import com.editingplatform.dtos.CreateNoteRequest;
import com.editingplatform.model.Status;
import com.editingplatform.model.User;
import com.editingplatform.model.Video;
import com.editingplatform.repository.NoteRepository;
import com.editingplatform.repository.UserRepository;
import com.editingplatform.repository.VideoRepository;
import com.editingplatform.security.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.editingplatform.model.Note;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/notes")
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
    public ResponseEntity<String> createNote(@RequestBody CreateNoteRequest request) {
        Note note = new Note();

        Video video = videoRepository.findById(request.videoId())
                .orElseThrow(() -> new RuntimeException("Video not found"));

        User author = userRepository.findById(currentUser.id())
                .orElseThrow(() -> new RuntimeException("User not found"));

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
}