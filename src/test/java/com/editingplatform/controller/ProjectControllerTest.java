package com.editingplatform.controller;

import com.editingplatform.dtos.ProjectDetailsDTO;
import com.editingplatform.dtos.ProjectMemberDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.model.Role;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sends real HTTP requests to ProjectController (without starting the whole app)
class ProjectControllerTest {

    private ProjectService projectService;
    private CurrentUser currentUser;
    private MockMvc mockMvc;

    private final UUID projectId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        projectService = mock(ProjectService.class);
        currentUser = mock(CurrentUser.class);
        when(currentUser.id()).thenReturn(userId);
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjectController(projectService, currentUser)).build();
    }

    // createdAt is left out (null) so the test does not depend on how dates are written as JSON
    private VersionSummaryDTO version(int versionNo) {
        return new VersionSummaryDTO(UUID.randomUUID(), versionNo, userId, null);
    }

    @Test
    void createProjectReturns201WithTheNewProject() throws Exception {
        when(projectService.createProject("My film", userId))
                .thenReturn(new ProjectSummaryDTO(projectId, "My film", null));

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"My film\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(projectId.toString()))
                .andExpect(jsonPath("$.title").value("My film"));

        verify(projectService).createProject("My film", userId);
    }

    @Test
    void getProjectsReturnsTheUsersProjects() throws Exception {
        when(projectService.getProjectsForCurrentUser(userId))
                .thenReturn(List.of(new ProjectSummaryDTO(projectId, "My film", 2)));

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("My film"))
                .andExpect(jsonPath("$[0].latestVersion").value(2));
    }

    @Test
    void getProjectDetailsReturnsTitleAndVersions() throws Exception {
        when(projectService.getProjectDetails(projectId, userId))
                .thenReturn(new ProjectDetailsDTO(projectId, "My film", 2, List.of(version(2), version(1))));

        mockMvc.perform(get("/api/projects/{projectId}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("My film"))
                .andExpect(jsonPath("$.latestVersion").value(2))
                .andExpect(jsonPath("$.versions.length()").value(2));
    }

    @Test
    void getLatestVersionUsesTheLatestEndpoint() throws Exception {
        // "/versions/latest" must not be mistaken for "/versions/{versionNo}"
        when(projectService.getLatestVersion(projectId, userId)).thenReturn(version(3));

        mockMvc.perform(get("/api/projects/{projectId}/versions/latest", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versionNo").value(3));

        verify(projectService, never()).getVersion(any(), anyInt(), any());
    }

    @Test
    void getVersionReturnsTheRequestedVersion() throws Exception {
        when(projectService.getVersion(projectId, 2, userId)).thenReturn(version(2));

        mockMvc.perform(get("/api/projects/{projectId}/versions/2", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versionNo").value(2));
    }

    @Test
    void getProjectMembersReturnsEmailAndRole() throws Exception {
        when(projectService.getProjectMembers(projectId, userId))
                .thenReturn(List.of(new ProjectMemberDTO(userId, "editor@example.com", Role.EDITOR)));

        mockMvc.perform(get("/api/projects/{projectId}/members", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("editor@example.com"))
                .andExpect(jsonPath("$[0].role").value("EDITOR"));
    }

    @Test
    void deleteProjectReturns204() throws Exception {
        mockMvc.perform(delete("/api/projects/{projectId}", projectId))
                .andExpect(status().isNoContent());

        verify(projectService).deleteProject(projectId, userId);
    }

    @Test
    void projectThatDoesNotExistGives404() throws Exception {
        when(projectService.getProjectDetails(projectId, userId))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));

        mockMvc.perform(get("/api/projects/{projectId}", projectId))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidProjectIdGives400() throws Exception {
        mockMvc.perform(get("/api/projects/not-a-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(projectService);
    }
}