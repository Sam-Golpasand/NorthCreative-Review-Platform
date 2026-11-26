package com.editingplatform;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@AutoConfigureMockMvc
class InviteIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbc;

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

    private UUID insertInvite(UUID projectId, int maxUses, int currentUses) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO invite_links (id, project_id, max_uses, current_uses) VALUES (?, ?, ?, ?)",
                id, projectId, maxUses, currentUses);
        return id;
    }

    private boolean inviteExists(UUID inviteId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM invite_links WHERE id = ?",
                Integer.class, inviteId) == 1;
    }

    private int currentUses(UUID inviteId) {
        return jdbc.queryForObject("SELECT current_uses FROM invite_links WHERE id = ?",
                Integer.class, inviteId);
    }

    private boolean isMember(UUID projectId, UUID userId) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM project_members WHERE project_id = ? AND user_id = ?",
                Integer.class, projectId, userId) == 1;
    }

    private int invitesForProject(UUID projectId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM invite_links WHERE project_id = ?",
                Integer.class, projectId);
    }

    private String randomEmail() {
        return UUID.randomUUID() + "@test.com";
    }

    // tests

    @Test
    void memberCreatesInvite_andOtherUserJoinsProject() throws Exception {
        // arrange an owner in a project and a user who is not in it
        String ownerEmail = UUID.randomUUID() + "@test.com";
        String joinerEmail = UUID.randomUUID() + "@test.com";
        UUID ownerId = insertUser(ownerEmail);
        UUID joinerId = insertUser(joinerEmail);
        UUID projectId = insertProjectWithMember(ownerId);

        // owner creates an invite with 1 use
        String body = mockMvc.perform(post("/api/invite_links/create")
                        .with(user(ownerEmail))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projectId": "%s", "maxUses": 1, "currentUses": 0}
                                """.formatted(projectId)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        UUID inviteId = UUID.fromString(body.replace("\"", ""));

        // the other user accepts it
        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId)
                        .with(user(joinerEmail)))
                .andExpect(status().isOk());

        // joiner is now a member, and the used-up invite is gone
        Integer memberRows = jdbc.queryForObject(
                "SELECT COUNT(*) FROM project_members WHERE project_id = ? AND user_id = ?",
                Integer.class, projectId, joinerId);
        assertEquals(1, memberRows);

        Integer inviteRows = jdbc.queryForObject(
                "SELECT COUNT(*) FROM invite_links WHERE id = ?",
                Integer.class, inviteId);
        assertEquals(0, inviteRows);
    }

    @Test
    void nonMemberCannotCreateInvite() throws Exception {
        UUID ownerId = insertUser(randomEmail());
        String strangerEmail = randomEmail();
        insertUser(strangerEmail);
        UUID projectId = insertProjectWithMember(ownerId);

        mockMvc.perform(post("/api/invite_links/create")
                        .with(user(strangerEmail))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projectId": "%s", "maxUses": 1, "currentUses": 0}
                                """.formatted(projectId)))
                .andExpect(status().isForbidden());

        assertEquals(0, invitesForProject(projectId));
    }

    @Test
    void createInviteWithZeroMaxUses_returns400() throws Exception {
        String ownerEmail = randomEmail();
        UUID projectId = insertProjectWithMember(insertUser(ownerEmail));

        mockMvc.perform(post("/api/invite_links/create")
                        .with(user(ownerEmail))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projectId": "%s", "maxUses": 0, "currentUses": 0}
                                """.formatted(projectId)))
                .andExpect(status().isBadRequest());

        assertEquals(0, invitesForProject(projectId));
    }

    @Test
    void notLoggedIn_cannotCreateInvite() throws Exception {
        UUID projectId = insertProjectWithMember(insertUser(randomEmail()));

        mockMvc.perform(post("/api/invite_links/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projectId": "%s", "maxUses": 1, "currentUses": 0}
                                """.formatted(projectId)))
                .andExpect(result -> assertNotEquals(200, result.getResponse().getStatus()));

        assertEquals(0, invitesForProject(projectId));
    }

    @Test
    void inviteWithTwoUses_staysAfterFirstAccept_andIsDeletedAfterSecond() throws Exception {
        UUID projectId = insertProjectWithMember(insertUser(randomEmail()));
        UUID inviteId = insertInvite(projectId, 2, 0);
        String firstEmail = randomEmail();
        String secondEmail = randomEmail();
        UUID firstId = insertUser(firstEmail);
        UUID secondId = insertUser(secondEmail);

        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId).with(user(firstEmail)))
                .andExpect(status().isOk());

        assertTrue(isMember(projectId, firstId));
        assertTrue(inviteExists(inviteId));
        assertEquals(1, currentUses(inviteId));

        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId).with(user(secondEmail)))
                .andExpect(status().isOk());

        assertTrue(isMember(projectId, secondId));
        assertFalse(inviteExists(inviteId));
    }

    @Test
    void acceptingWhenAlreadyMember_doesNotUseInvite() throws Exception {
        String ownerEmail = randomEmail();
        UUID projectId = insertProjectWithMember(insertUser(ownerEmail));
        UUID inviteId = insertInvite(projectId, 1, 0);

        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId).with(user(ownerEmail)))
                .andExpect(status().isOk());

        assertTrue(inviteExists(inviteId));
        assertEquals(0, currentUses(inviteId));
    }

    @Test
    void acceptingUsedUpInvite_returns404() throws Exception {
        UUID projectId = insertProjectWithMember(insertUser(randomEmail()));
        UUID inviteId = insertInvite(projectId, 1, 0);
        String firstEmail = randomEmail();
        String lateEmail = randomEmail();
        insertUser(firstEmail);
        UUID lateId = insertUser(lateEmail);

        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId).with(user(firstEmail)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId).with(user(lateEmail)))
                .andExpect(status().isNotFound());

        assertFalse(isMember(projectId, lateId));
    }

    @Test
    void memberCanDeleteInvite() throws Exception {
        String ownerEmail = randomEmail();
        UUID projectId = insertProjectWithMember(insertUser(ownerEmail));
        UUID inviteId = insertInvite(projectId, 3, 0);

        mockMvc.perform(delete("/api/invite_links/{id}/delete", inviteId).with(user(ownerEmail)))
                .andExpect(status().isOk());

        assertFalse(inviteExists(inviteId));
    }

    @Test
    void nonMemberCannotDeleteInvite() throws Exception {
        UUID projectId = insertProjectWithMember(insertUser(randomEmail()));
        UUID inviteId = insertInvite(projectId, 3, 0);
        String strangerEmail = randomEmail();
        insertUser(strangerEmail);

        mockMvc.perform(delete("/api/invite_links/{id}/delete", inviteId).with(user(strangerEmail)))
                .andExpect(status().isForbidden());

        assertTrue(inviteExists(inviteId));
    }

    @Test
    void isValid_trueWithUsesLeft_falseAfterUsedUp() throws Exception {
        String ownerEmail = randomEmail();
        UUID projectId = insertProjectWithMember(insertUser(ownerEmail));
        UUID inviteId = insertInvite(projectId, 1, 0);
        String joinerEmail = randomEmail();
        insertUser(joinerEmail);

        mockMvc.perform(get("/api/invite_links/{id}/isValid", inviteId).with(user(ownerEmail)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId).with(user(joinerEmail)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/invite_links/{id}/isValid", inviteId).with(user(ownerEmail)))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }
}