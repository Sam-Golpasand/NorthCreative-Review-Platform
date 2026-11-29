package com.editingplatform.controller;


import com.editingplatform.dtos.CreateProjectRequest;
import com.editingplatform.dtos.ProjectDetailsDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.dtos.ProjectMemberDTO;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.ProjectService;
import org.springframework.http.HttpStatus;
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

    @PostMapping
    public ResponseEntity<ProjectSummaryDTO> createProject(
            @RequestBody CreateProjectRequest request
            ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(projectService.createProject(request.title(), currentUser.id()));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable UUID projectId) {

        projectService.deleteProject(projectId, currentUser.id());
        return ResponseEntity.noContent().build();
    }

    // For the overview of all the user's projects
    @GetMapping
    public ResponseEntity<List<ProjectSummaryDTO>> getProjectsForUser() {

        return ResponseEntity.ok(
                projectService.getProjectsForCurrentUser(currentUser.id())
        );
    }

    // Everything needed for displaying a single project (except the video)
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectDetailsDTO> getProjectDetails(
            @PathVariable UUID projectId) {

        return ResponseEntity.ok(
                projectService.getProjectDetails(projectId, currentUser.id())
        );
    }

    // Find latest version
    @GetMapping("/{projectId}/versions/latest")
    public ResponseEntity<VersionSummaryDTO> getLatestVersion(
            @PathVariable UUID projectId) {

        return ResponseEntity.ok(
                projectService.getLatestVersion(projectId, currentUser.id())
        );
    }

    // Find specific version
    @GetMapping("/{projectId}/versions/{versionNo}")
    public ResponseEntity<VersionSummaryDTO> getVersion(
            @PathVariable UUID projectId,
            @PathVariable int versionNo) {

        return ResponseEntity.ok(
                projectService.getVersion(projectId, versionNo, currentUser.id())
        );
    }

    @GetMapping("/{projectId}/members")
    public ResponseEntity<List<ProjectMemberDTO>> getProjectMembers(
        @PathVariable UUID projectId) {

        return ResponseEntity.ok(
            projectService.getProjectMembers(projectId, currentUser.id()));
    }
}