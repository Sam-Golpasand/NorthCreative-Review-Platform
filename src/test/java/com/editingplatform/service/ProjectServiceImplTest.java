package com.editingplatform.service;

import com.editingplatform.dtos.ProjectDetailsDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.model.Project;
import com.editingplatform.model.User;
import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.VideoRepository;
import com.editingplatform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


import java.io.IOException;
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
    void getProjectDetailsThrowsNotFoumdWhenProjectNotFound() {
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
    void getVersionThrowsNotFoundIfUserNotMember() {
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
    void getVersionThrowsNotFoundIfVersionMissing() {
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
    void getLatestVersionThrowsNotFoundIfUserNotMember() {
        when(projectRepository.getProjectForUser(projectId, userId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.getVersion(projectId, 1, userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Project not found", exception.getReason());
        verifyNoInteractions(videoRepository);
    }

    @Test
    void getLatestVersionThrowsNotFoundIfNoVersionsExist() {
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
    void getLatestVersionThrowsNotFoundIfVersionMissing() {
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
    void createProjectReturnsProjectSummary() {
        String title = "My Film";
        User user = mock(User.class);
        ProjectSummaryDTO expected = new ProjectSummaryDTO(projectId, title, null);

        Project savedProject = mock(Project.class);

        when(savedProject.getId()).thenReturn(projectId);
        when(savedProject.getTitle()).thenReturn(title);
        when(userRepository.getReferenceById(userId)).thenReturn(user);
        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        ProjectSummaryDTO result = projectService.createProject(title, userId);

        assertEquals(expected, result);

        ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
        verify(projectRepository).save(captor.capture());
        Project actualSavedProject = captor.getValue();
        assertEquals(title, actualSavedProject.getTitle());
        assertEquals(user, actualSavedProject.getCreatedBy());
        assertTrue(actualSavedProject.getUsers().contains(user));
    }

    @Test
    void createProjectTrimsTitle() {
        String title = "  My Film   ";
        String trimmedTitle = "My Film";

        User user = mock(User.class);
        Project savedProject = mock(Project.class);

        when(userRepository.getReferenceById(userId)).thenReturn(user);
        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        projectService.createProject(title, userId);

        ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
        verify(projectRepository).save(captor.capture());
        Project actualSavedProject = captor.getValue();
        assertEquals(trimmedTitle, actualSavedProject.getTitle());
    }

    @Test
    void createProjectNullTitleThrowsBadRequest() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.createProject(null, userId));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid title", exception.getReason());
        verifyNoInteractions(userRepository, projectRepository);
    }

    @Test
    void createProjectEmptyTitleThrowsBadRequest() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.createProject("", userId));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid title", exception.getReason());
        verifyNoInteractions(userRepository, projectRepository);
    }

    @Test
    void createProjectThrowsBadRequestIfWhiteSpaceTitle() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.createProject("   ", userId));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid title", exception.getReason());
        verifyNoInteractions(userRepository, projectRepository);
    }

    @Test
    void createProject255CharactersAccepted() {
        String title = "a".repeat(255);
        User user = mock(User.class);
        Project savedProject = mock(Project.class);

        when(userRepository.getReferenceById(userId)).thenReturn(user);
        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        projectService.createProject(title, userId);

        verify(userRepository).getReferenceById(userId);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void createProject256CharactersThrowsBadRequest() {
        String title = "a".repeat(256);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.createProject(title, userId));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid title", exception.getReason());
        verifyNoInteractions(userRepository, projectRepository);
    }

    @Test
    void createProject255CharactersPlusSpacesTrimmedAndAccepted() {
        String title = "a".repeat(255) + "          ";
        User user = mock(User.class);
        Project savedProject = mock(Project.class);

        when(userRepository.getReferenceById(userId)).thenReturn(user);
        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        projectService.createProject(title, userId);

        ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
        verify(projectRepository).save(captor.capture());

        assertEquals("a".repeat(255), captor.getValue().getTitle());
    }

    // deleteProject tests
    private final String filePath1 = "00000000-0000-0000-0000-000000000004";
    private final String filePath2 = "00000000-0000-0000-0000-000000000005";

    @Test
    void deleteProjectDeletesRowsBeforeFiles() throws IOException {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", 1)));
        when(projectRepository.existsByIdAndCreatedById(projectId, userId)).thenReturn(true);

        List<String> filePaths = List.of(filePath1, filePath2);
        when(videoRepository.findFilePathsByProjectId(projectId)).thenReturn(filePaths);

        projectService.deleteProject(projectId, userId);

        // database deletes need to happen before storage deletes, so we don't have rows without a video file
        InOrder inOrder = inOrder(projectRepository, fileStorageService);
        inOrder.verify(projectRepository).deleteById(projectId);
        inOrder.verify(fileStorageService).delete(filePath1);
        inOrder.verify(fileStorageService).delete(filePath2);
    }

    @Test
    void deleteProjectThrowsNotFoundAndNothingDeletedIfNotMember() {
        when(projectRepository.getProjectForUser(projectId, userId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.deleteProject(projectId, userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(projectRepository, never()).deleteById(any());
        verifyNoInteractions(videoRepository);
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void deleteProjectThrowsForbiddenAndNothingDeletedIfNotCreator() {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", 1)));
        when(projectRepository.existsByIdAndCreatedById(projectId, userId)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.deleteProject(projectId, userId));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        assertEquals("Only creator may delete project", exception.getReason());

        // nothing must be deleted
        verify(projectRepository, never()).deleteById(any());
        verifyNoInteractions(videoRepository);
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void deleteProjectDeletesProjectWithoutInteractingWithStorageIfNoVideosExist() {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", 0)));
        when(projectRepository.existsByIdAndCreatedById(projectId, userId)).thenReturn(true);
        when(videoRepository.findFilePathsByProjectId(projectId)).thenReturn(List.of());

        projectService.deleteProject(projectId, userId);

        verify(projectRepository).deleteById(projectId);
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void deleteProjectContinuesDeletingRemainingFilesQuietlyIfIOExceptionThrown() throws Exception {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", 2)));
        when(projectRepository.existsByIdAndCreatedById(projectId, userId)).thenReturn(true);

        List<String> filePaths = List.of(filePath1, filePath2);
        when(videoRepository.findFilePathsByProjectId(projectId)).thenReturn(filePaths);

        // delete throws an IOException, second delete should still be attempted
        doThrow(new IOException("Storage failure")).when(fileStorageService).delete(filePath1);
        assertDoesNotThrow(() -> projectService.deleteProject(projectId, userId));

        verify(projectRepository).deleteById(projectId);
        verify(fileStorageService).delete(filePath1);
        verify(fileStorageService).delete(filePath2);
    }

    @Test
    void deleteProjectContinuesDeletingRemainingFilesQuietlyIfRuntimeExceptionThrown() throws IOException {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", 2)));
        when(projectRepository.existsByIdAndCreatedById(projectId, userId)).thenReturn(true);

        List<String> filePaths = List.of(filePath1, filePath2);
        when(videoRepository.findFilePathsByProjectId(projectId)).thenReturn(filePaths);

        doThrow(new RuntimeException("Unexpected storage error")).when(fileStorageService).delete(filePath1);
        assertDoesNotThrow(() -> projectService.deleteProject(projectId, userId));

        verify(projectRepository).deleteById(projectId);
        verify(fileStorageService).delete(filePath1);
        verify(fileStorageService).delete(filePath2);
    }

    @Test
    void deleteProjectNoFilesDeletedIfDatabaseDeleteFails() {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "My Film", 1)));
        when(projectRepository.existsByIdAndCreatedById(projectId, userId)).thenReturn(true);

        List<String> filePaths = List.of(filePath1);
        when(videoRepository.findFilePathsByProjectId(projectId)).thenReturn(filePaths);

        // Database delete fails
        doThrow(new RuntimeException("Database error")).when(projectRepository).deleteById(projectId);
        assertThrows(RuntimeException.class, () -> projectService.deleteProject(projectId, userId));

        // no videos deleted
        verify(projectRepository).deleteById(projectId);
        verifyNoInteractions(fileStorageService);
    }
 }