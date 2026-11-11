package com.editingplatform.dtos;

import java.util.List;
import java.util.UUID;

public record ProjectDetailsDTO(
        UUID id,
        String title,
        Integer latestVersion,
        List<VersionSummaryDTO> versions
) {}