package com.editingplatform.controller;

import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.VideoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests GET /api/projects/{projectId}/versions/{versionNo}/video (redirect to the video in cloud storage)
class VideoControllerStreamTest {

    private VideoService videoService;
    private CurrentUser currentUser;
    private MockMvc mockMvc;

    private final UUID projectId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        videoService = mock(VideoService.class);
        currentUser = mock(CurrentUser.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new VideoController(videoService, currentUser)).build();
    }

    @Test
    void streamVideoRedirectsToTheVideoUrl() throws Exception {
        String videoUrl = "https://storage.example.com/video.mp4?signature=abc";
        when(currentUser.id()).thenReturn(userId);
        when(videoService.getVideoUrl(projectId, 2, userId)).thenReturn(videoUrl);

        mockMvc.perform(get("/api/projects/{projectId}/versions/2/video", projectId))
                .andExpect(status().isFound())                    // 302
                .andExpect(header().string("Location", videoUrl));
    }

    @Test
    void streamVideoGives404WhenVersionDoesNotExist() throws Exception {
        when(currentUser.id()).thenReturn(userId);
        when(videoService.getVideoUrl(projectId, 99, userId))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Version not found"));

        mockMvc.perform(get("/api/projects/{projectId}/versions/99/video", projectId))
                .andExpect(status().isNotFound());
    }

    @Test
    void streamVideoGives401WhenNotLoggedIn() throws Exception {
        when(currentUser.id()).thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        mockMvc.perform(get("/api/projects/{projectId}/versions/1/video", projectId))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(videoService);
    }
}
