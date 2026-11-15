package com.editingplatform.service;

import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.VideoRepository;
import com.editingplatform.repository.UserRepository;
import com.editingplatform.dtos.ProjectSummaryDTO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;


import java.util.UUID;
import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VideoServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private VideoRepository videoRepository;
    @Mock private FileStorageService fileStorageService;

    @InjectMocks private VideoServiceImpl videoService;

    private final UUID projectId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    // Will need time for this
    @Test
    void uploadsValidMp4AsFirstVersion() throws Exception {

    }

    @Test
    void rejectsEmptyVideo() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.mp4", "video/mp4", new byte[0]);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, file, userId)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("File is empty", exception.getReason());
        verifyNoInteractions(fileStorageService, videoRepository);
    }

    @Test
    void rejectsInvalidVideoFormat() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "fake.mp4", "video/mp4",
                "This is not a real MP4".getBytes()
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, file, userId)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid file format", exception.getReason());
        verifyNoInteractions(fileStorageService, videoRepository);
    }

    @Test
    void storageFailureReturns500WithoutSavingVideo() throws Exception {
        byte[] mp4Header = {
                0, 0, 0, 12, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm'
        };

        MockMultipartFile file = new MockMultipartFile(
                "file", "video.mp4", "video/mp4", mp4Header
        );

        ProjectSummaryDTO project = mock(ProjectSummaryDTO.class);

        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(project));

        when(fileStorageService.store(file))
                .thenThrow(new IOException("Disk full"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, file, userId)
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
        assertEquals("Could not store video", exception.getReason());

        verify(videoRepository, never()).save(any());
    }
}