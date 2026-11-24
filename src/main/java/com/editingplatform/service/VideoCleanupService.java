package com.editingplatform.service;

import org.springframework.beans.factory.annotation.Autowired;
import com.editingplatform.model.Video;
import com.editingplatform.repository.VideoCleanupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class VideoCleanupService {
    private static final Logger log = LoggerFactory.getLogger(VideoCleanupService.class);
    private final VideoCleanupRepository repository;
    private final FileStorageService fileStorageService;
    private final int retentionDays;
    private final Clock clock;

    @Autowired
    public VideoCleanupService(VideoCleanupRepository repository,
                               FileStorageService fileStorageService,
                               @Value("${video.cleanup.retention-days}") int retentionDays) {
        this(repository, fileStorageService, retentionDays, Clock.systemDefaultZone());
    }

    // Package-visible constructor for unit tests.
    VideoCleanupService(VideoCleanupRepository repository, FileStorageService fileStorageService, int retentionDays, Clock clock) {
        if (retentionDays < 1) throw new IllegalArgumentException("retentionDays must be positive");
        this.repository = repository;
        this.fileStorageService = fileStorageService;
        this.retentionDays = retentionDays;
        this.clock = clock;
    }

    public void cleanupExpiredVideos() {
        LocalDateTime cutoff = LocalDateTime.now(clock).minusDays(retentionDays);
        for (Video video : repository.findExpired(cutoff)) {
            try {
                deleteVideo(video);
            } catch (IOException | RuntimeException e) {
                log.error("Failed to clean up video {}. Will retry next run.", video.getId(), e);
            }
        }
    }

    // Now uses filestorageservice to delete the videos (and no path safety checks needed)
    private void deleteVideo(Video video) throws IOException {
        fileStorageService.delete(video.getFilePath());
        video.setDeletedAt(LocalDateTime.now(clock));
        repository.save(video);
        log.info("Cleaned up video {}", video.getId());
    }
}
