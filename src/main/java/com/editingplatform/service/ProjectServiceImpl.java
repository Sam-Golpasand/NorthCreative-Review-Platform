package com.editingplatform.service;

import com.editingplatform.dtos.ProjectDetailsDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.model.Project;
import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.UserRepository;
import com.editingplatform.repository.VideoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final VideoRepository videoRepository;
    private final UserRepository userRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            VideoRepository videoRepository,
            UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.videoRepository = videoRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<ProjectSummaryDTO> getProjectsForCurrentUser(UUID userId) {
        return projectRepository.getProjectsForUser(userId);
    }

    @Override
    public ProjectDetailsDTO getProjectDetails(
            UUID projectId, UUID userId) {

        ProjectSummaryDTO project = findProject(projectId, userId);

        List<VersionSummaryDTO> versions =
                videoRepository.getVersionsForProject(projectId);

        return new ProjectDetailsDTO(
                project.id(),
                project.title(),
                project.latestVersion(),
                versions
        );
    }

    @Override
    public VersionSummaryDTO getVersion(
            UUID projectId, int versionNo, UUID userId) {

        findProject(projectId, userId);

        return videoRepository.getVersion(projectId, versionNo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Version not found"
                ));
    }

    @Override
    public VersionSummaryDTO getLatestVersion(
            UUID projectId, UUID userId) {

        ProjectSummaryDTO project = findProject(projectId, userId);

        Integer latestVersion = project.latestVersion();

        if (latestVersion == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Project has no versions"
            );
        }

        return videoRepository.getVersion(projectId, latestVersion)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Version not found"
                ));
    }

    private ProjectSummaryDTO findProject(
            UUID projectId, UUID userId) {

        return projectRepository.getProjectForUser(projectId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"
                ));
    }

    @Transactional
    public ProjectSummaryDTO createProject(
        String title, UUID userId) {

        if (title.isEmpty() || title.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid title");
        }
        title = title.trim();

        Project project = new Project();

        project.setTitle(title);
        project.setCreatedBy(userRepository.getReferenceById(userId));
        project.getUsers().add(userRepository.getReferenceById(userId));

        Project saved = projectRepository.save(project);
        return new ProjectSummaryDTO(saved.getId(), saved.getTitle(), null);
    }
}