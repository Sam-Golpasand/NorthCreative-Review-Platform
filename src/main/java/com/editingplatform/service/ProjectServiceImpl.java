package com.editingplatform.service;

import com.editingplatform.dtos.ProjectDetailsDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.dtos.ProjectMemberDTO;
import com.editingplatform.model.Project;
import com.editingplatform.model.User;
import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.UserRepository;
import com.editingplatform.repository.VideoRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final VideoRepository videoRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            VideoRepository videoRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService) {
        this.projectRepository = projectRepository;
        this.videoRepository = videoRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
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

    @Override
    @Transactional
    public ProjectSummaryDTO createProject(
        String title, UUID userId) {

        if (title == null) { throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Invalid title");}

        title = title.trim();
        if (title.isEmpty() || title.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid title");
        }

        Project project = new Project();
        User user = userRepository.getReferenceById(userId);

        project.setTitle(title);
        project.setCreatedBy(user);
        project.getUsers().add(user);

        Project saved = projectRepository.save(project);
        return new ProjectSummaryDTO(saved.getId(), saved.getTitle(), null);
    }

    @Override
    public void deleteProject(UUID projectId, UUID userId) {

        // Validates membership or throws NOT FOUND
        findProject(projectId, userId);

        if (!projectRepository.existsByIdAndCreatedById(projectId, userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only creator may delete project");
        }

        List<String> filePaths = videoRepository.findFilePathsByProjectId(projectId);

        projectRepository.deleteById(projectId);

        for (String filePath: filePaths) {
            deleteQuietly(filePath);
        }
    }

    @Override
    public List<ProjectMemberDTO> getProjectMembers(UUID projectId, UUID userId) {
        findProject(projectId, userId);
        return projectRepository.findProjectMembers(projectId);
    }
    
    private ProjectSummaryDTO findProject(
            UUID projectId, UUID userId) {

        return projectRepository.getProjectForUser(projectId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"
                ));
    }

    // TODO this should be in VideoService no?
    private void deleteQuietly(String filePath) {
        try {
            fileStorageService.delete(filePath);
        } catch (IOException | RuntimeException e) {
            log.warn("Could not delete video file {}", filePath, e);
        }
    }
}