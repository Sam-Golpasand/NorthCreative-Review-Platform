package com.editingplatform.dtos;

import java.util.UUID;

// We don't want to return the entire model object, this is enough for showing a users projects
public record ProjectSummaryDTO(
        UUID id,
        String title,
        Integer latestVersion // Could be null
) {}
