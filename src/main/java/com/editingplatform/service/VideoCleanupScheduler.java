package com.editingplatform.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
@ConditionalOnProperty(name = "video.cleanup.enabled", havingValue = "true")
public class VideoCleanupScheduler {
    private final VideoCleanupService service;
    public VideoCleanupScheduler(VideoCleanupService service) { this.service = service; }

    @Scheduled(cron = "${video.cleanup.cron:0 0 2 * * *}")
    public void run() { service.cleanupExpiredVideos(); }
}
