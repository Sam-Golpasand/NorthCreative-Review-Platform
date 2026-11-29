package com.editingplatform.service;

import com.editingplatform.dtos.ProjectDetailsDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.dtos.ProjectMemberDTO;

import java.util.List;
import java.util.UUID;

public interface ProjectService {

    List<ProjectSummaryDTO> getProjectsForCurrentUser(UUID userId);

    ProjectDetailsDTO getProjectDetails(UUID projectId, UUID userId);

    VersionSummaryDTO getVersion(
            UUID projectId, int versionNo, UUID userId);

    VersionSummaryDTO getLatestVersion(UUID projectId, UUID userId);

    ProjectSummaryDTO createProject(String title, UUID userId);

    void deleteProject(UUID projectId, UUID userId);

    List<ProjectMemberDTO> getProjectMembers(UUID projectId, UUID userId);
}
