package com.editingplatform.controller;

import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.VideoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.UUID;


@RestController
@RequestMapping("/api/projects/{projectId}/versions")
@CrossOrigin(origins = "http://localhost:5173")
public class VideoController {

    private final VideoService videoService;
    private final CurrentUser currentUser;

    public VideoController(VideoService videoService, CurrentUser currentUser) {
        this.videoService = videoService;
        this.currentUser = currentUser;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VersionSummaryDTO> uploadVideo(
            @PathVariable UUID projectId,
            @RequestParam("file") MultipartFile file) {

        VersionSummaryDTO video = videoService.uploadVideo(
                projectId,
                file,
                currentUser.id()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(video);
    }

    // When a resource is temporarily available at a different URL,
    // the server responds with 302 Found, previously known as "Moved Temporarily"
    // The client follows the Location header to reach the resource.
    // Because the redirect is temporary, clients keep using the original URI for future requests.
    // source: http.dev/302
    @GetMapping("/{versionNo}/video")
    public ResponseEntity<Void> streamVideo(@PathVariable UUID projectId,
                                            @PathVariable int versionNo) {
        String videoUrl = videoService.getVideoUrl(projectId, versionNo, currentUser.id());
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(videoUrl))
                .build();
    }
}
