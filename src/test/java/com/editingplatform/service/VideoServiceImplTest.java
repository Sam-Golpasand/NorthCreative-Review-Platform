package com.editingplatform.service;

import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.dtos.VersionSummaryDTO;
import com.editingplatform.model.Video;
import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.UserRepository;
import com.editingplatform.repository.VideoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.io.FileNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class VideoServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private VideoRepository videoRepository;
    @Mock private FileStorageService fileStorageService;
    @Mock private VideoCompressionService compressionService;
    @Mock private CompressedVideo compressedVideo;

    @InjectMocks private VideoServiceImpl videoService;

    private final UUID projectId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    private final byte[] mp4Bytes = {0, 0, 0, 12, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm'};

    @Test
    void rejectsEmptyFile() {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "empty.mp4", "video/mp4", new byte[0]);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, emptyFile, userId));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("File is empty", exception.getReason());
        verifyNoInteractions(projectRepository, fileStorageService, videoRepository);
    }

    @Test
    void rejectsFileThatIsNotMp4() {
        MockMultipartFile fakeFile = new MockMultipartFile(          // Turns String into bytes
                "file", "fake.mp4", "video/mp4", "Fake MP4".getBytes());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, fakeFile, userId));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid file format", exception.getReason());
        verifyNoInteractions(projectRepository, fileStorageService, videoRepository);
    }

    @Test
    void rejectsFileShorterThanEightBytes() {
        MockMultipartFile tinyFile = new MockMultipartFile(
                "file", "tiny.mp4", "video/mp4", new byte[]{1, 2, 3});

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, tinyFile, userId));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid file format", exception.getReason());
        verifyNoInteractions(projectRepository, fileStorageService, videoRepository);
    }

    @Test
    void unreadableFileGivesINTERNAL_SERVER_ERROR() throws Exception {
        // a fake file whose getInputStream() during 'store' fails
        MultipartFile brokenFile = mock(MultipartFile.class);
        when(brokenFile.isEmpty()).thenReturn(false);
        when(brokenFile.getInputStream()).thenThrow(new IOException("read error"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, brokenFile, userId));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
        assertEquals("Could not store video", exception.getReason());
        verifyNoInteractions(projectRepository, fileStorageService, videoRepository);
    }

    @Test
    void rejectsUnknownProjectOrNonMember() {
        MockMultipartFile validFile = new MockMultipartFile(
                "file", "video.mp4", "video/mp4", mp4Bytes);
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, validFile, userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Project not found", exception.getReason());
        verifyNoInteractions(fileStorageService, videoRepository);
    }

    @Test
    void firstUploadBecomesVersionOne() throws Exception {
        MockMultipartFile validFile = new MockMultipartFile(
                "file", "video.mp4", "video/mp4", mp4Bytes);

        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "Film", null)));

        when(compressionService.compress(validFile)).thenReturn(compressedVideo);
        when(fileStorageService.store(compressedVideo)).thenReturn("filepath");

        UUID savedId = UUID.randomUUID();
        LocalDateTime savedTime = LocalDateTime.of(2026, 11, 16, 12, 0);
        Video savedVideo = mock(Video.class);
        when(savedVideo.getId()).thenReturn(savedId);
        when(savedVideo.getVersionNo()).thenReturn(1);
        when(savedVideo.getCreatedAt()).thenReturn(savedTime);
        when(videoRepository.save(any(Video.class))).thenReturn(savedVideo);

        VersionSummaryDTO result = videoService.uploadVideo(projectId, validFile, userId);

        assertEquals(savedId, result.id());
        assertEquals(userId, result.uploaderId());

        // Checks if the filepath and version no of the actual saved video matches what it's supposed to
        ArgumentCaptor<Video> captor = ArgumentCaptor.forClass(Video.class);
        verify(videoRepository).save(captor.capture());
        Video actuallySavedVideo = captor.getValue();
        assertEquals(1, actuallySavedVideo.getVersionNo());
        assertEquals("filepath", actuallySavedVideo.getFilePath());
    }

    @Test
    void UploadGetsNextVersionNumber() throws Exception {
        MockMultipartFile validFile = new MockMultipartFile(
                "file", "video.mp4", "video/mp4", mp4Bytes);
        when(projectRepository.getProjectForUser(projectId, userId))           // Latest version = 3
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "Film", 3)));
        when(compressionService.compress(validFile)).thenReturn(compressedVideo);
        when(fileStorageService.store(compressedVideo)).thenReturn("filepath");

        Video savedVideo = mock(Video.class);
        when(savedVideo.getId()).thenReturn(UUID.randomUUID());
        when(savedVideo.getVersionNo()).thenReturn(4);
        when(savedVideo.getCreatedAt()).thenReturn(LocalDateTime.now());
        when(videoRepository.save(any(Video.class))).thenReturn(savedVideo);

        videoService.uploadVideo(projectId, validFile, userId);

        ArgumentCaptor<Video> captor = ArgumentCaptor.forClass(Video.class);
        verify(videoRepository).save(captor.capture());
        assertEquals(4, captor.getValue().getVersionNo());
        verify(fileStorageService, never()).delete(any());
    }

    @Test
    void storageFailureGivesINTERNAL_SERVER_ERRORAndSavesNothing() throws Exception {
        MockMultipartFile validFile = new MockMultipartFile(
                "file", "video.mp4", "video/mp4", mp4Bytes);
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "Film", null)));
        when(compressionService.compress(validFile)).thenReturn(compressedVideo);
        when(fileStorageService.store(compressedVideo)).thenThrow(new IOException("Disk full"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, validFile, userId));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
        assertEquals("Could not store video", exception.getReason());
        verify(videoRepository, never()).save(any());
        verify(fileStorageService, never()).delete(any());
    }

    @Test
    void constraintViolationGivesCONFLICTAndDeletesTheStoredFile() throws Exception {
        MockMultipartFile validFile = new MockMultipartFile(
                "file", "video.mp4", "video/mp4", mp4Bytes);
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "Film", 1)));
        when(compressionService.compress(validFile)).thenReturn(compressedVideo);
        when(fileStorageService.store(compressedVideo)).thenReturn("filepath");
        when(videoRepository.save(any(Video.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, validFile, userId));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(fileStorageService).delete("filepath");
    }

    @Test
    void otherSaveFailureIsRethrownAndDeletesTheStoredFile() throws Exception {
        MockMultipartFile validFile = new MockMultipartFile(
                "file", "video.mp4", "video/mp4", mp4Bytes);
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "Film", 1)));
        when(compressionService.compress(validFile)).thenReturn(compressedVideo);
        when(fileStorageService.store(compressedVideo)).thenReturn("filepath");
        when(videoRepository.save(any(Video.class)))
                .thenThrow(new IllegalStateException("boom"));

        assertThrows(IllegalStateException.class,
                () -> videoService.uploadVideo(projectId, validFile, userId));

        verify(fileStorageService).delete("filepath");
    }


    @Test
    void failedCleanupDoesNotHideTheOriginalError() throws Exception {
        MockMultipartFile validFile = new MockMultipartFile(
                "file", "video.mp4", "video/mp4", mp4Bytes);
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "Film", 1)));
        when(compressionService.compress(validFile)).thenReturn(compressedVideo);
        when(fileStorageService.store(compressedVideo)).thenReturn("filepath");
        when(videoRepository.save(any(Video.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate"));
        doThrow(new IOException("cannot delete"))
                .when(fileStorageService).delete("filepath");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.uploadVideo(projectId, validFile, userId));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }
  
    @Test
    void videoUrlIsReturnedForMember() {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "Film", 2)));
        when(videoRepository.findFilePath(projectId, 2)).thenReturn(Optional.of("stored-key"));
        when(fileStorageService.getPlaybackUrl("stored-key"))
                .thenReturn("https://storage.example.com/stored-key?signature=abc");

        String url = videoService.getVideoUrl(projectId, 2, userId);

        assertEquals("https://storage.example.com/stored-key?signature=abc", url);
    }

    @Test
    void videoUrlGivesNOT_FOUNDForNonMember() {
        when(projectRepository.getProjectForUser(projectId, userId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.getVideoUrl(projectId, 1, userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Project not found", exception.getReason());
        verifyNoInteractions(videoRepository, fileStorageService);
    }

    @Test
    void videoUrlGivesNOT_FOUNDWhenVersionDoesNotExist() {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "Film", 2)));
        when(videoRepository.findFilePath(projectId, 99)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> videoService.getVideoUrl(projectId, 99, userId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Version not found", exception.getReason());
        verifyNoInteractions(fileStorageService);
    }


}