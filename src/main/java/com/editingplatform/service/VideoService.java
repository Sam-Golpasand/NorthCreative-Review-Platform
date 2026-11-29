package com.editingplatform.service;

import com.editingplatform.dtos.VersionSummaryDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface VideoService {
    VersionSummaryDTO uploadVideo(
            UUID projectId,
            MultipartFile file,
            UUID userId);

    String getVideoUrl(
            UUID projectId,
            int versionNo,
            UUID userId);
}
