package com.editingplatform;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@AutoConfigureMockMvc
class NoteIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbc;

    private static final String EDL = """
            TITLE: Test
            FCM: NON-DROP FRAME

            001  AX       V     C        00:00:00:00 00:00:00:01 01:00:12:00 01:00:12:01
            * LOC: 01:00:12:00 RED fix the color grade here
            """;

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

    private UUID insertVideo(UUID projectId, UUID uploaderId, int versionNo) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO video (id, version_no, project_id, uploader_id, file_path, created_at)
                VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """, id, versionNo, projectId, uploaderId, "key-" + id);
        return id;
    }

    private UUID insertNote(UUID videoId, UUID authorId, long timeStamp,
                            boolean published, String status, String comment) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO notes (id, video_id, author_id, time_stamp, note_duration,
                                   is_published, status, color, comment)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, id, videoId, authorId, timeStamp, 0f, published, status, "red", comment);
        return id;
    }

    private boolean isPublished(UUID noteId) {
        return jdbc.queryForObject("SELECT is_published FROM notes WHERE id = ?",
                Boolean.class, noteId);
    }

    private int notesForVideo(UUID videoId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM notes WHERE video_id = ?",
                Integer.class, videoId);
    }

    private String randomEmail() {
        return UUID.randomUUID() + "@test.com";
    }

    // tests

    @Test
    void published_returnsOnlyPublishedNotes_sortedByTime() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        UUID videoId = insertVideo(projectId, userId, 1);
        insertNote(videoId, userId, 5000, true, "ACTIVE", "second");
        insertNote(videoId, userId, 1000, true, "ACTIVE", "first");
        insertNote(videoId, userId, 3000, false, "ACTIVE", "draft");

        mockMvc.perform(get("/api/projects/{p}/versions/{v}/notes/published", projectId, 1)
                        .with(user(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].comment").value("first"))
                .andExpect(jsonPath("$[1].comment").value("second"))
                .andExpect(jsonPath("$[0].published").value(true));
    }

    @Test
    void unpublished_returnsOnlyMyOwnDrafts() throws Exception {
        String myEmail = randomEmail();
        UUID myId = insertUser(myEmail);
        UUID otherId = insertUser(randomEmail());
        UUID projectId = insertProjectWithMember(myId);
        UUID videoId = insertVideo(projectId, myId, 1);
        insertNote(videoId, myId, 1000, false, "ACTIVE", "my draft");
        insertNote(videoId, otherId, 2000, false, "ACTIVE", "their draft");
        insertNote(videoId, myId, 3000, true, "ACTIVE", "my published");

        mockMvc.perform(get("/api/projects/{p}/versions/{v}/notes/unpublished", projectId, 1)
                        .with(user(myEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].comment").value("my draft"))
                .andExpect(jsonPath("$[0].published").value(false));
    }

    @Test
    void submit_publishesOnlyMyDrafts() throws Exception {
        String myEmail = randomEmail();
        UUID myId = insertUser(myEmail);
        UUID otherId = insertUser(randomEmail());
        UUID projectId = insertProjectWithMember(myId);
        UUID videoId = insertVideo(projectId, myId, 1);
        UUID mine1 = insertNote(videoId, myId, 1000, false, "ACTIVE", "mine 1");
        UUID mine2 = insertNote(videoId, myId, 2000, false, "ACTIVE", "mine 2");
        UUID theirs = insertNote(videoId, otherId, 3000, false, "ACTIVE", "theirs");

        mockMvc.perform(post("/api/projects/{p}/versions/{v}/notes/submit", projectId, 1)
                        .with(user(myEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.submitted").value(2));

        assertTrue(isPublished(mine1));
        assertTrue(isPublished(mine2));
        assertFalse(isPublished(theirs));
    }

    @Test
    void download_containsOnlyPublishedActiveNotes() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        UUID videoId = insertVideo(projectId, userId, 1);
        insertNote(videoId, userId, 1000, true, "ACTIVE", "exported note");
        insertNote(videoId, userId, 2000, false, "ACTIVE", "draft note");
        insertNote(videoId, userId, 3000, true, "ORPHANED", "orphaned note");

        mockMvc.perform(get("/api/projects/{p}/versions/{v}/markers/download", projectId, 1)
                        .with(user(email).roles("EDITOR")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(header().string("Content-Disposition", containsString("notes.fcpxml")))
                .andExpect(content().string(containsString("exported note")))
                .andExpect(content().string(not(containsString("draft note"))))
                .andExpect(content().string(not(containsString("orphaned note"))));
    }

    @Test
    void customerCannotDownloadMarkers() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        insertVideo(projectId, userId, 1);

        mockMvc.perform(get("/api/projects/{p}/versions/{v}/markers/download", projectId, 1)
                        .with(user(email).roles("CUSTOMER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void importEdl_savesPublishedNotesForCurrentUser() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        UUID videoId = insertVideo(projectId, userId, 1);
        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.edl", "text/plain", EDL.getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/projects/{p}/versions/{v}/markers/import", projectId, 1)
                        .file(file)
                        .with(user(email).roles("EDITOR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imported").value(1));

        assertEquals(1, notesForVideo(videoId));
        assertEquals("fix the color grade here", jdbc.queryForObject(
                "SELECT comment FROM notes WHERE video_id = ?", String.class, videoId));
        assertEquals(userId, jdbc.queryForObject(
                "SELECT author_id FROM notes WHERE video_id = ?", UUID.class, videoId));
        assertTrue(jdbc.queryForObject(
                "SELECT is_published FROM notes WHERE video_id = ?", Boolean.class, videoId));
    }

    @Test
    void importWrongFileType_returns400() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        UUID videoId = insertVideo(projectId, userId, 1);
        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.txt", "text/plain", EDL.getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/projects/{p}/versions/{v}/markers/import", projectId, 1)
                        .file(file)
                        .with(user(email).roles("EDITOR")))
                .andExpect(status().isBadRequest());

        assertEquals(0, notesForVideo(videoId));
    }

    @Test
    void importToMissingVersion_returns404() throws Exception {
        String email = randomEmail();
        UUID projectId = insertProjectWithMember(insertUser(email));
        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.edl", "text/plain", EDL.getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/projects/{p}/versions/{v}/markers/import", projectId, 7)
                        .file(file)
                        .with(user(email).roles("EDITOR")))
                .andExpect(status().isNotFound());
    }

    @Test
    void customerCannotImportMarkers() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        UUID videoId = insertVideo(projectId, userId, 1);
        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.edl", "text/plain", EDL.getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/projects/{p}/versions/{v}/markers/import", projectId, 1)
                        .file(file)
                        .with(user(email).roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        assertEquals(0, notesForVideo(videoId));
    }
}
