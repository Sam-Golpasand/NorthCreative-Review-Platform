package com.editingplatform.controller;


import com.editingplatform.dtos.ProjectDetailsDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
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

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }


    // Til overview af alle projects for en user
    @GetMapping
    public ResponseEntity<List<ProjectSummaryDTO>> getProjectsForUser(
            @RequestParam UUID userId) {

        return ResponseEntity.ok(
                projectService.getProjectsForCurrentUser(userId)
        );
    }


    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectDetailsDTO> getProjectDetails(
            @PathVariable UUID projectId,
            @RequestParam UUID userId) {

        return ResponseEntity.ok(
                projectService.getProjectDetails(projectId, userId)
        );
    }

    // Til at finde latest version
    @GetMapping("/{projectId}/versions/latest")
    public ResponseEntity<VersionSummaryDTO> getLatestVersion(
            @PathVariable UUID projectId,
            @RequestParam UUID userId) {

        return ResponseEntity.ok(
                projectService.getLatestVersion(projectId, userId)
        );
    }

    // Find specifik version
    @GetMapping("/{projectId}/versions/{versionNo}")
    public ResponseEntity<VersionSummaryDTO> getVersion(
            @PathVariable UUID projectId,
            @PathVariable int versionNo,
            @RequestParam UUID userId) {

        return ResponseEntity.ok(
                projectService.getVersion(projectId, versionNo, userId)
        );
    }
}