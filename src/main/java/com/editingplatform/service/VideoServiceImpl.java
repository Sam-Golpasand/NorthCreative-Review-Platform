package com.editingplatform.service;


import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.model.Video;
import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.UserRepository;
import com.editingplatform.repository.VideoRepository;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class VideoServiceImpl implements VideoService {
    private final ProjectRepository projectRepository;
    private final VideoRepository videoRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final VideoCompressionService compressionService;

    private static final Logger log = LoggerFactory.getLogger(VideoServiceImpl.class);

    public VideoServiceImpl(ProjectRepository projectRepository,
                            VideoRepository videoRepository,
                            UserRepository userRepository,
                            FileStorageService fileStorageService, 
                            VideoCompressionService compressionService) {
        this.projectRepository = projectRepository;
        this.videoRepository = videoRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.compressionService = compressionService;
    }

    @Override
    public VersionSummaryDTO uploadVideo(
            UUID projectId,
            MultipartFile file,
            UUID userId) {

        try {
            if (file.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "File is empty");
            }
            if (!isMp4(file)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid file format");
            }

            ProjectSummaryDTO projectSummaryDTO = projectRepository.getProjectForUser(projectId, userId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Project not found"
                    ));

            Integer latest = projectSummaryDTO.latestVersion();
            int nextVersionNo = (latest == null) ? 1 : latest + 1;

            String originalKey = fileStorageService.store(file);

            String filePath = UUID.randomUUID().toString();
            try {
                Path original = fileStorageService.load(originalKey).getFile().toPath();
                compressionService.compress(original, original.resolveSibling(filePath));
            } catch (VideoCompressionException e) {
                deleteQuietly(filePath);
                throw new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_CONTENT, "Could not process video: " + e.getMessage(), e);
            } finally {
                deleteQuietly(originalKey);
            }

            Video uploadedVideo = new Video();
            uploadedVideo.setVersionNo(nextVersionNo);
            uploadedVideo.setProject(projectRepository.getReferenceById(projectId));
            uploadedVideo.setUploader(userRepository.getReferenceById(userId));
            uploadedVideo.setCreatedAt(LocalDateTime.now());
            uploadedVideo.setFilePath(filePath);

            try {
                Video saved = videoRepository.save(uploadedVideo);
                return new VersionSummaryDTO(
                        saved.getId(),
                        saved.getVersionNo(),
                        userId,
                        saved.getCreatedAt());
            } catch (DataIntegrityViolationException e) {
                deleteQuietly(filePath);
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Could not save video entity", e);
            } catch (RuntimeException e) {
                deleteQuietly(filePath);
                throw e;
            }

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Could not store video", e);
        }

    }

    public Resource getVideoFile(
            UUID projectId,
            int versionNo,
            UUID userId) {

        findProject(projectId, userId);
        String filePath = findFilePath(projectId, versionNo);

        try {
            return fileStorageService.load(filePath);
        } catch (FileNotFoundException e) {
            log.error("Video file missing for project {} version {}: {}", projectId, versionNo, filePath, e);
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Video file not found", e);
        } catch (IOException e) {
            log.error("Could not read video file {}", filePath, e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Could not read video", e);
        }
    }

    private void deleteQuietly(String filePath) {
        try {
            fileStorageService.delete(filePath);
        } catch (IOException | RuntimeException e) {
            log.warn("Could not delete video file {}", filePath, e);
        }
    }


    private boolean isMp4(MultipartFile file) throws IOException {
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(12);

            if (header.length < 8) {
                return false;
            }
            //Bytes 4-7 in Mp4 = ftyp
            return new String(
                    header, 4, 4, StandardCharsets.US_ASCII)
                    .equals("ftyp");
        }
    }

    private ProjectSummaryDTO findProject(
            UUID projectId, UUID userId) {

        return projectRepository.getProjectForUser(projectId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"
                ));
    }

    private String findFilePath(
            UUID projectId, int versionNo) {
        return videoRepository.findFilePath(projectId, versionNo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Version not found"
                ));
    }
}
