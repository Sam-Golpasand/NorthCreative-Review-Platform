package com.editingplatform.controller;


import com.editingplatform.dtos.ProjectDetailsDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "http://localhost:5173")
public class ProjectController {

    private final ProjectService projectService;
    private final CurrentUser currentUser;

    public ProjectController(ProjectService projectService, CurrentUser currentUser) {
        this.projectService = projectService;
        this.currentUser = currentUser;
    }


    // Til overview af alle projects for en user
    @GetMapping
    public ResponseEntity<List<ProjectSummaryDTO>> getProjectsForUser() {

        return ResponseEntity.ok(
                projectService.getProjectsForCurrentUser(currentUser.id())
        );
    }


    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectDetailsDTO> getProjectDetails(
            @PathVariable UUID projectId) {

        return ResponseEntity.ok(
                projectService.getProjectDetails(projectId, currentUser.id())
        );
    }

    // Til at finde latest version
    @GetMapping("/{projectId}/versions/latest")
    public ResponseEntity<VersionSummaryDTO> getLatestVersion(
            @PathVariable UUID projectId) {

        return ResponseEntity.ok(
                projectService.getLatestVersion(projectId, currentUser.id())
        );
    }

    // Find specifik version
    @GetMapping("/{projectId}/versions/{versionNo}")
    public ResponseEntity<VersionSummaryDTO> getVersion(
            @PathVariable UUID projectId,
            @PathVariable int versionNo) {

        return ResponseEntity.ok(
                projectService.getVersion(projectId, versionNo, currentUser.id())
        );
    }
}