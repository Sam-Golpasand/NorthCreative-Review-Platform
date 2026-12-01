package com.editingplatform;

import com.editingplatform.service.FileStorageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@AutoConfigureMockMvc
class ProjectIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbc;

    // so deleting a project doesn't try to reach the real cloud storage
    @MockitoBean FileStorageService fileStorageService;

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
        addMember(id, ownerId);
        return id;
    }

    private void addMember(UUID projectId, UUID userId) {
        jdbc.update("INSERT INTO project_members (project_id, user_id) VALUES (?, ?)",
                projectId, userId);
    }

    private UUID insertVideo(UUID projectId, UUID uploaderId, int versionNo, String filePath) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO video (id, version_no, project_id, uploader_id, file_path, created_at)
                VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """, id, versionNo, projectId, uploaderId, filePath);
        return id;
    }

    private UUID insertNote(UUID videoId, UUID authorId) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO notes (id, video_id, author_id, time_stamp, note_duration,
                                   is_published, status, color, comment)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, id, videoId, authorId, 1000L, 0f, true, "ACTIVE", "red", "a note");
        return id;
    }

    private UUID insertInvite(UUID projectId) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO invite_links (id, project_id, max_uses, current_uses) VALUES (?, ?, ?, ?)",
                id, projectId, 1, 0);
        return id;
    }

    private int count(String table, UUID id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE id = ?",
                Integer.class, id);
    }

    private boolean projectExists(UUID projectId) {
        return count("projects", projectId) == 1;
    }

    private String randomEmail() {
        return UUID.randomUUID() + "@test.com";
    }

    // tests

    @Test
    void editorCreatesProject_andIsCreatorAndMember() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);

        mockMvc.perform(post("/api/projects")
                        .with(user(email).roles("EDITOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "  My project  "}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("My project"))
                .andExpect(jsonPath("$.latestVersion").doesNotExist());

        UUID projectId = jdbc.queryForObject(
                "SELECT id FROM projects WHERE created_by = ?", UUID.class, userId);
        Integer memberRows = jdbc.queryForObject(
                "SELECT COUNT(*) FROM project_members WHERE project_id = ? AND user_id = ?",
                Integer.class, projectId, userId);
        assertEquals(1, memberRows);
    }

    @Test
    void createProjectWithBlankTitle_returns400() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);

        mockMvc.perform(post("/api/projects")
                        .with(user(email).roles("EDITOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "   "}
                                """))
                .andExpect(status().isBadRequest());

        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM projects WHERE created_by = ?", Integer.class, userId));
    }

    @Test
    void customerCannotCreateProject() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);

        mockMvc.perform(post("/api/projects")
                        .with(user(email).roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Nope"}
                                """))
                .andExpect(status().isForbidden());

        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM projects WHERE created_by = ?", Integer.class, userId));
    }

    @Test
    void listProjects_onlyShowsProjectsUserIsMemberOf() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID ownProject = insertProjectWithMember(userId);
        UUID joinedProject = insertProjectWithMember(insertUser(randomEmail()));
        addMember(joinedProject, userId);
        insertProjectWithMember(insertUser(randomEmail())); // someone else's project

        mockMvc.perform(get("/api/projects").with(user(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.containsInAnyOrder(
                        ownProject.toString(), joinedProject.toString())));
    }

    @Test
    void projectDetails_containsAllVersions() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        insertVideo(projectId, userId, 1, "key-1");
        insertVideo(projectId, userId, 2, "key-2");

        mockMvc.perform(get("/api/projects/{id}", projectId).with(user(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId.toString()))
                .andExpect(jsonPath("$.latestVersion").value(2))
                .andExpect(jsonPath("$.versions.length()").value(2));
    }

    @Test
    void nonMemberCannotSeeProject_returns404() throws Exception {
        UUID projectId = insertProjectWithMember(insertUser(randomEmail()));
        String strangerEmail = randomEmail();
        insertUser(strangerEmail);

        mockMvc.perform(get("/api/projects/{id}", projectId).with(user(strangerEmail)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/projects/{id}/members", projectId).with(user(strangerEmail)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/projects/{id}/versions/latest", projectId).with(user(strangerEmail)))
                .andExpect(status().isNotFound());
    }

    @Test
    void latestVersion_returnsHighestVersion() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        insertVideo(projectId, userId, 1, "key-1");
        UUID v2 = insertVideo(projectId, userId, 2, "key-2");

        mockMvc.perform(get("/api/projects/{id}/versions/latest", projectId).with(user(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(v2.toString()))
                .andExpect(jsonPath("$.versionNo").value(2))
                .andExpect(jsonPath("$.uploaderId").value(userId.toString()));
    }

    @Test
    void latestVersion_withNoVideos_returns404() throws Exception {
        String email = randomEmail();
        UUID projectId = insertProjectWithMember(insertUser(email));

        mockMvc.perform(get("/api/projects/{id}/versions/latest", projectId).with(user(email)))
                .andExpect(status().isNotFound());
    }

    @Test
    void specificVersion_foundAndMissing() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        insertVideo(projectId, userId, 1, "key-1");

        mockMvc.perform(get("/api/projects/{id}/versions/{no}", projectId, 1).with(user(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versionNo").value(1));

        mockMvc.perform(get("/api/projects/{id}/versions/{no}", projectId, 5).with(user(email)))
                .andExpect(status().isNotFound());
    }

    @Test
    void members_listsEveryMember() throws Exception {
        String ownerEmail = randomEmail();
        String otherEmail = randomEmail();
        UUID projectId = insertProjectWithMember(insertUser(ownerEmail));
        addMember(projectId, insertUser(otherEmail));

        mockMvc.perform(get("/api/projects/{id}/members", projectId).with(user(ownerEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].email").value(org.hamcrest.Matchers.containsInAnyOrder(
                        ownerEmail, otherEmail)));
    }

    @Test
    void creatorDeletesProject_removesVideosNotesInvitesAndFiles() throws Exception {
        String email = randomEmail();
        UUID userId = insertUser(email);
        UUID projectId = insertProjectWithMember(userId);
        UUID videoId = insertVideo(projectId, userId, 1, "key-to-delete");
        UUID noteId = insertNote(videoId, userId);
        UUID inviteId = insertInvite(projectId);

        mockMvc.perform(delete("/api/projects/{id}", projectId).with(user(email).roles("EDITOR")))
                .andExpect(status().isNoContent());

        assertFalse(projectExists(projectId));
        assertEquals(0, count("video", videoId));
        assertEquals(0, count("notes", noteId));
        assertEquals(0, count("invite_links", inviteId));
        verify(fileStorageService).delete("key-to-delete");
    }

    @Test
    void memberWhoIsNotCreatorCannotDeleteProject() throws Exception {
        UUID projectId = insertProjectWithMember(insertUser(randomEmail()));
        String memberEmail = randomEmail();
        addMember(projectId, insertUser(memberEmail));

        mockMvc.perform(delete("/api/projects/{id}", projectId).with(user(memberEmail).roles("EDITOR")))
                .andExpect(status().isForbidden());

        assertTrue(projectExists(projectId));
    }

    @Test
    void nonMemberCannotDeleteProject_returns404() throws Exception {
        UUID projectId = insertProjectWithMember(insertUser(randomEmail()));
        String strangerEmail = randomEmail();
        insertUser(strangerEmail);

        mockMvc.perform(delete("/api/projects/{id}", projectId).with(user(strangerEmail).roles("EDITOR")))
                .andExpect(status().isNotFound());

        assertTrue(projectExists(projectId));
    }

    @Test
    void notLoggedIn_cannotListProjects() throws Exception {
        mockMvc.perform(get("/api/projects").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
