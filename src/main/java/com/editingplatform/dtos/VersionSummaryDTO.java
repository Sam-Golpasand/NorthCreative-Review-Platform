package com.editingplatform.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record VersionSummaryDTO(
        UUID id,
        int versionNo,
        UUID uploaderId,
        LocalDateTime createdAt
) {}
