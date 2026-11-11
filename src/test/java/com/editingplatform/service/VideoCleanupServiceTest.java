package com.editingplatform.service;

import com.editingplatform.model.Video;
import com.editingplatform.repository.VideoCleanupRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VideoCleanupServiceTest {

    @TempDir
    Path uploadFolder;

    @Test
    void deletesExpiredVideoFile() throws Exception {
        VideoCleanupRepository repository = mock(VideoCleanupRepository.class);

        Path videoFile = uploadFolder.resolve("old-video.mp4");
        Files.writeString(videoFile, "test video content");

        Video video = new Video();
        video.setFilePath("old-video.mp4");

        when(repository.findExpired(any(LocalDateTime.class)))
                .thenReturn(List.of(video));

        Clock clock = Clock.fixed(
                Instant.parse("2026-11-01T12:00:00Z"),
                ZoneOffset.UTC
        );

        VideoCleanupService service =
                new VideoCleanupService(repository, uploadFolder, 30, clock);

        service.cleanupExpiredVideos();

        assertFalse(Files.exists(videoFile));
        assertNotNull(video.getDeletedAt());
        verify(repository).save(video);
    }

    @Test
    void keepsVideosWhenNoneAreExpired() throws Exception {
        VideoCleanupRepository repository = mock(VideoCleanupRepository.class);

        Path videoFile = uploadFolder.resolve("active-video.mp4");
        Files.writeString(videoFile, "active video content");

        when(repository.findExpired(any(LocalDateTime.class)))
            .thenReturn(List.of());

        Clock clock = Clock.fixed(
                Instant.parse("2026-11-01T12:00:00Z"),
                ZoneOffset.UTC
        );

        VideoCleanupService service =
                new VideoCleanupService(repository, uploadFolder, 30, clock);

        service.cleanupExpiredVideos();

        assertTrue(Files.exists(videoFile));
        verify(repository, never()).save(any(Video.class));
    }

    @Test
    void refusesToDeleteFilesOutsideUploadFolder() throws Exception {
        VideoCleanupRepository repository = mock(VideoCleanupRepository.class);

        Video video = new Video();
        video.setFilePath("../important-file.txt");

        when(repository.findExpired(any(LocalDateTime.class)))
                .thenReturn(List.of(video));

        Clock clock = Clock.fixed(
                Instant.parse("2026-11-01T12:00:00Z"),
                ZoneOffset.UTC
        );

        VideoCleanupService service =
                new VideoCleanupService(repository, uploadFolder, 30, clock);

        service.cleanupExpiredVideos();

        assertNull(video.getDeletedAt());
        verify(repository, never()).save(any(Video.class));
    }
}