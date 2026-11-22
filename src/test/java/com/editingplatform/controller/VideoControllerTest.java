package com.editingplatform.controller;

import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.VideoService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VideoControllerTest {

    private VideoService videoService;
    private CurrentUser currentUser;
    private VideoController videoController;

    private UUID projectId;
    private UUID userId;
    private MockMultipartFile file;
    private VersionSummaryDTO video;

    @BeforeEach
    void setUp() {
        videoService = mock(VideoService.class);
        currentUser = mock(CurrentUser.class);

        videoController = new VideoController(
                videoService, currentUser);

        projectId = UUID.randomUUID();
        userId = UUID.randomUUID();

        file = new MockMultipartFile(
                "file",
                "video.mp4",
                "video/mp4",
                new byte[]{1, 2, 3, 4}
        );

        video = new VersionSummaryDTO(
                UUID.randomUUID(),
                1,
                userId,
                LocalDateTime.now()
        );
    }

    @Test
    void uploadVideoReturnsCreatedStatus() {
        when(currentUser.id()).thenReturn(userId);
        when(videoService.uploadVideo(projectId, file, userId))
                .thenReturn(video);

        ResponseEntity<VersionSummaryDTO> response =
                videoController.uploadVideo(projectId, file);

        assertEquals(HttpStatus.CREATED,
                response.getStatusCode());
    }

    @Test
    void uploadVideoReturnsCorrectResponseBody() {
        when(currentUser.id()).thenReturn(userId);
        when(videoService.uploadVideo(projectId, file, userId))
                .thenReturn(video);

        ResponseEntity<VersionSummaryDTO> response =
                videoController.uploadVideo(projectId, file);

        assertEquals(video, response.getBody());
    }

    @Test
    void uploadVideoPassesCorrectArgumentsToService() {
        when(currentUser.id()).thenReturn(userId);
        when(videoService.uploadVideo(projectId, file, userId))
                .thenReturn(video);

        videoController.uploadVideo(projectId, file);

        verify(currentUser).id();
        verify(videoService).uploadVideo(projectId, file, userId);
    }

    @Test
    void uploadVideoPropagatesServiceException() {
        when(currentUser.id()).thenReturn(userId);

        when(videoService.uploadVideo(projectId, file, userId))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid video file"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoController.uploadVideo(projectId, file)
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());
        assertEquals("Invalid video file",
                exception.getReason());
    }

    @Test
    void uploadVideoFailsWhenUserIsNotAuthenticated() {
        when(currentUser.id())
                .thenThrow(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoController.uploadVideo(projectId, file)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatusCode());

        verifyNoInteractions(videoService);
    }
}
