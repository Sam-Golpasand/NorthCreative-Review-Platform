package com.editingplatform.service;

import com.editingplatform.dtos.ProjectSummaryDTO;

import java.util.List;
import java.util.UUID;

public interface ProjectService {
    List<ProjectSummaryDTO> getProjectsForCurrentUser(UUID userId);
}
