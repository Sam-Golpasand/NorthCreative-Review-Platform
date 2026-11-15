package com.editingplatform.service;

import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.VideoRepository;
import com.editingplatform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private VideoRepository videoRepository;
    @Mock private FileStorageService fileStorageService;

    @InjectMocks private ProjectServiceImpl projectService;

    private final UUID projectId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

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

    @Test
    void getProjectDetails() {
    }

    @Test
    void getVersion() {
    }

    @Test
    void getLatestVersion() {
    }

    @Test
    void createProject() {
    }

    @Test
    void deleteProject() {
    }
}