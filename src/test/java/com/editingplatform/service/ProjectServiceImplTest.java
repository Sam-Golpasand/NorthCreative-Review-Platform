package com.editingplatform.service;

import com.editingplatform.dtos.ProjectDetailsDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.VideoRepository;
import com.editingplatform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private VideoRepository videoRepository;
    @Mock private FileStorageService fileStorageService;

    @InjectMocks private ProjectServiceImpl projectService;

    private final UUID projectId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private final UUID videoId = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private final LocalDateTime timestamp = LocalDateTime.of(2026, 11, 16, 12, 0);

    // Tests coming in hot
    @Test
    void returnsProjectsForCurrentUser() {
        List<ProjectSummaryDTO> expected = List.of(
                new ProjectSummaryDTO(projectId, "My film", 2));
        when(projectRepository.getProjectsForUser(userId)).thenReturn(expected);

        List<ProjectSummaryDTO> result = projectService.getProjectsForCurrentUser(userId);

        assertSame(expected, result);
        verify(projectRepository).getProjectsForUser(userId);
    }

    // getProjectDetails should return NOT_FOUND if a project doesn't exist,
    // or if the user is not a member
    @Test
    void getProjectDetailsThrowsNOT_FOUNDWhenProjectNotFound() {
        when(projectRepository.getProjectForUser(projectId, userId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.getProjectDetails(projectId, userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Project not found", exception.getReason());
        verifyNoInteractions(videoRepository);
    }

    @Test
    void getProjectDetailsReturnsProjectAndVersions() {
        List<VersionSummaryDTO> versions = List.of(
                new VersionSummaryDTO(videoId, 1, userId, timestamp));
        ProjectDetailsDTO expected = new ProjectDetailsDTO(projectId, "My Film", 1, versions);

        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", 1)));
        when(videoRepository.getVersionsForProject(projectId)).thenReturn(versions);

        ProjectDetailsDTO result = projectService.getProjectDetails(projectId, userId);

        assertEquals(expected, result);
        verify(projectRepository).getProjectForUser(projectId, userId);
        verify(videoRepository).getVersionsForProject(projectId);
    }

    // getVersion tests
    @Test
    void getVersionReturnsVersionDetails() {
        VersionSummaryDTO expected = new VersionSummaryDTO(videoId,1, userId, timestamp);

        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", 1)));
        when(videoRepository.getVersion(projectId, 1)).thenReturn(Optional.of(expected));

        VersionSummaryDTO result = projectService.getVersion(projectId,1,userId);

        assertEquals(expected, result);
        verify(projectRepository).getProjectForUser(projectId, userId);
        verify(videoRepository).getVersion(projectId,1);
    }

    @Test
    void getVersionReturnsNOT_FOUNDIfUserNotMember() {
        when(projectRepository.getProjectForUser(projectId, userId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.getVersion(projectId, 1, userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Project not found", exception.getReason());
        verifyNoInteractions(videoRepository);
    }

    // Should return a different error message
    @Test
    void getVersionReturnsNOT_FOUNDIfVersionMissing() {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", 3)));
        when(videoRepository.getVersion(projectId,3)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.getVersion(projectId,3,  userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Version not found", exception.getReason());
    }

    // getLatestVersion tests
    @Test
    void getLatestVersionReturnsLatestVersion() {
        VersionSummaryDTO expected = new VersionSummaryDTO(videoId,3, userId, timestamp);

        when(projectRepository.getProjectForUser(projectId, userId)).thenReturn(
                Optional.of(new ProjectSummaryDTO(projectId, "My Film", 3)));
        when(videoRepository.getVersion(projectId, 3)).thenReturn(Optional.of(expected));

        VersionSummaryDTO result = projectService.getLatestVersion(projectId, userId);

        assertEquals(expected, result);
        verify(videoRepository, never()).getVersion(projectId, 2);
    }

    @Test
    void getLatestVersionReturnsNOT_FOUNDIfUserNotMember() {
        when(projectRepository.getProjectForUser(projectId, userId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.getVersion(projectId, 1, userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Project not found", exception.getReason());
        verifyNoInteractions(videoRepository);
    }

    @Test
    void getLatestVersionReturnsNOT_FOUNDIfNoVersionsExist() {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", null)));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.getLatestVersion(projectId, userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Project has no versions", exception.getReason());
        verifyNoInteractions(videoRepository);
    }

    @Test
    void getLatestVersionReturnsNOT_FOUNDIfVersionMissing() {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", 3)));
        when(videoRepository.getVersion(projectId,3)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.getVersion(projectId,3,  userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Version not found", exception.getReason());
    }

    // CreateProject tests
    @Test
    void CreateProjectReturnProjectSummary() {}
}