package com.editingplatform;

import com.editingplatform.service.CompressedVideo;
import com.editingplatform.service.FileStorageService;
import com.editingplatform.service.VideoCompressionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@AutoConfigureMockMvc
class VideoIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbc;

    // no ffmpeg or cloud storage in tests
    @MockitoBean VideoCompressionService compressionService;
    @MockitoBean FileStorageService fileStorageService;

    // bytes 4-7 are "ftyp", which is what the upload checks for
    private static final byte[] MP4_BYTES =
            {0, 0, 0, 0x18, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm'};

    private final CompressedVideo compressed = mock(CompressedVideo.class);

    @BeforeEach
    void stubStorage() throws Exception {
        when(compressionService.compress(any(MultipartFile.class))).thenReturn(compressed);
        when(fileStorageService.store(any())).thenReturn("stored-key");
    }

    // helpers

    private UUID insertUser(String email) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO users (id, email, password_hash, role) VALUES (?, ?, ?, ?)",
                id, email, "{noop}password", "EDITOR");
        return id;
    }

    private UUID insertProjectWithMember(UUID ownerId) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO projects (id, title, created_by) VALUES (?, ?, ?)",
                id, "Test project", ownerId);
        jdbc.update("INSERT INTO project_members (project_id, user_id) VALUES (?, ?)",
                id, ownerId);
        return id;
    }

    private void insertVideo(UUID projectId, UUID uploaderId, int versionNo, String filePath) {
        jdbc.update("""
                INSERT INTO video (id, version_no, project_id, uploader_id, file_path, created_at)
                VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """, UUID.randomUUID(), versionNo, projectId, uploaderId, filePath);
    }

    private int videosForProject(UUID projectId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM video WHERE project_id = ?",
                Integer.class, projectId);
    }

    private MockMultipartFile mp4() {
        return new MockMultipartFile("file", "clip.mp4", "video/mp4", MP4_BYTES);
    }

    private String randomEmail() {
        return UUID.randomUUID() + "@test.com";
    }

    // tests

    @Test
    void uploadTwice_createsVersion1Then2() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);

        mockMvc.perform(multipart("/api/projects/{p}/versions", projectId)
                        .file(mp4())
                        .with(user(email).roles("EDITOR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.versionNo").value(1))
                .andExpect(jsonPath("$.uploaderId").value(userId.toString()));

        mockMvc.perform(multipart("/api/projects/{p}/versions", projectId)
                        .file(mp4())
                        .with(user(email).roles("EDITOR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.versionNo").value(2));

        assertEquals(2, videosForProject(projectId));
        assertEquals("stored-key", jdbc.queryForObject(
                "SELECT file_path FROM video WHERE project_id = ? AND version_no = 1",
                String.class, projectId));
        verify(fileStorageService, times(2)).store(compressed);
    }

    @Test
    void uploadNonMp4_returns400_andStoresNothing() throws Exception {
        String email = randomEmail();
        UUID projectId = insertProjectWithMember(insertUser(email));
        MockMultipartFile notVideo = new MockMultipartFile(
                "file", "notes.txt", "text/plain", "just some text here".getBytes());

        mockMvc.perform(multipart("/api/projects/{p}/versions", projectId)
                        .file(notVideo)
                        .with(user(email).roles("EDITOR")))
                .andExpect(status().isBadRequest());

        assertEquals(0, videosForProject(projectId));
        verifyNoInteractions(compressionService, fileStorageService);
    }

    @Test
    void nonMemberCannotUpload_returns404() throws Exception {
        UUID projectId = insertProjectWithMember(insertUser(randomEmail()));
        String strangerEmail = randomEmail();
        insertUser(strangerEmail);

        mockMvc.perform(multipart("/api/projects/{p}/versions", projectId)
                        .file(mp4())
                        .with(user(strangerEmail).roles("EDITOR")))
                .andExpect(status().isNotFound());

        assertEquals(0, videosForProject(projectId));
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void customerCannotUpload() throws Exception {
        String email = randomEmail();
        UUID projectId = insertProjectWithMember(insertUser(email));

        mockMvc.perform(multipart("/api/projects/{p}/versions", projectId)
                        .file(mp4())
                        .with(user(email).roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        assertEquals(0, videosForProject(projectId));
    }

    @Test
    void streamVideo_redirectsToPlaybackUrl() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        insertVideo(projectId, userId, 1, "video-key");
        when(fileStorageService.getPlaybackUrl("video-key")).thenReturn("https://cdn.test/video-key");

        mockMvc.perform(get("/api/projects/{p}/versions/{v}/video", projectId, 1).with(user(email)))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://cdn.test/video-key"));
    }

    @Test
    void streamMissingVersion_returns404() throws Exception {
        String email = randomEmail();
        UUID projectId = insertProjectWithMember(insertUser(email));

        mockMvc.perform(get("/api/projects/{p}/versions/{v}/video", projectId, 3).with(user(email)))
                .andExpect(status().isNotFound());
    }

    @Test
    void nonMemberCannotStream_returns404() throws Exception {
        UUID ownerId = insertUser(randomEmail());
        UUID projectId = insertProjectWithMember(ownerId);
        insertVideo(projectId, ownerId, 1, "secret-key");
        String strangerEmail = randomEmail();
        insertUser(strangerEmail);

        mockMvc.perform(get("/api/projects/{p}/versions/{v}/video", projectId, 1).with(user(strangerEmail)))
                .andExpect(status().isNotFound());

        verify(fileStorageService, never()).getPlaybackUrl(any());
    }
}
