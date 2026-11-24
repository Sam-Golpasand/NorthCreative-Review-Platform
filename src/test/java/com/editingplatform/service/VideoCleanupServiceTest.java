package com.editingplatform.service;

import com.editingplatform.model.Video;
import com.editingplatform.repository.VideoCleanupRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VideoCleanupServiceTest {

    @Test
    void deletesExpiredVideoFile() throws Exception {
        VideoCleanupRepository repository = mock(VideoCleanupRepository.class);
        FileStorageService fileStorageService = mock(FileStorageService.class);

        Video video = new Video();
        video.setFilePath("old-video.mp4");

        when(repository.findExpired(any(LocalDateTime.class)))
                .thenReturn(List.of(video));

        Clock clock = Clock.fixed(
                Instant.parse("2026-11-01T12:00:00Z"),
                ZoneOffset.UTC
        );

        VideoCleanupService service =
                new VideoCleanupService(repository, fileStorageService, 30, clock);

        service.cleanupExpiredVideos();

        InOrder inOrder = inOrder(fileStorageService, repository);
        inOrder.verify(fileStorageService).delete("old-video.mp4");
        inOrder.verify(repository).save(video);
        assertNotNull(video.getDeletedAt());
    }

    @Test
    void keepsVideosWhenNoneAreExpired() throws Exception {
        VideoCleanupRepository repository = mock(VideoCleanupRepository.class);
        FileStorageService fileStorageService = mock(FileStorageService.class);

        when(repository.findExpired(any(LocalDateTime.class)))
            .thenReturn(List.of());

        Clock clock = Clock.fixed(
                Instant.parse("2026-11-01T12:00:00Z"),
                ZoneOffset.UTC
        );

        VideoCleanupService service =
                new VideoCleanupService(repository, fileStorageService, 30, clock);

        service.cleanupExpiredVideos();

        verifyNoInteractions(fileStorageService);
        verify(repository, never()).save(any(Video.class));
    }
}