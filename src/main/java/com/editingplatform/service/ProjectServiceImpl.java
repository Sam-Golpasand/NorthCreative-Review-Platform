package com.editingplatform.service;

import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }


    public List<ProjectSummaryDTO> getProjectsForCurrentUser(UUID userId) {
        return projectRepository.getProjectsForUser(userId);
    }
}