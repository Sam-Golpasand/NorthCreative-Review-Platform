package com.editingplatform.service;

import org.springframework.beans.factory.annotation.Autowired;
import com.editingplatform.model.Video;
import com.editingplatform.repository.VideoCleanupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class VideoCleanupService {
    private static final Logger log = LoggerFactory.getLogger(VideoCleanupService.class);
    private final VideoCleanupRepository repository;
    private final Path storageRoot;
    private final int retentionDays;
    private final Clock clock;

    @Autowired
    public VideoCleanupService(VideoCleanupRepository repository,
                               @Value("${video.storage.root:./data/uploads}") String storageRoot,
                               @Value("${video.cleanup.retention-days:30}") int retentionDays) {
        this(repository, Path.of(storageRoot), retentionDays, Clock.systemDefaultZone());
    }

    // Package-visible constructor for unit tests.
    VideoCleanupService(VideoCleanupRepository repository, Path storageRoot, int retentionDays, Clock clock) {
        if (retentionDays < 1) throw new IllegalArgumentException("retentionDays must be positive");
        this.repository = repository;
        this.storageRoot = storageRoot.toAbsolutePath().normalize();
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

    private void deleteVideo(Video video) throws IOException {
        // Only delete relative paths inside the configured upload directory.
        Path relative = Path.of(video.getFilePath());
        if (relative.isAbsolute()) throw new IOException("Absolute video path not allowed");
        Path file = storageRoot.resolve(relative).normalize();
        if (!file.startsWith(storageRoot) || file.equals(storageRoot)) {
            throw new IOException("Video path escapes upload directory");
        }
        // Do not follow symlinks: protect against deleting a file outside storage root.
        if (Files.isSymbolicLink(file)) throw new IOException("Symbolic link not allowed");
        Files.deleteIfExists(file); // Missing files are safe to retry after a prior partial success.
        video.setDeletedAt(LocalDateTime.now(clock));
        repository.save(video);
        log.info("Cleaned up video {}", video.getId());
    }
}
