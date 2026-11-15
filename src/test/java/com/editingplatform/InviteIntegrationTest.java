package com.editingplatform;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//TODO wait for session to be implemented before completing these tests
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
@AutoConfigureMockMvc
class InviteIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbc;

    //helpers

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

    private String (String email) {
        return "Basic " + Base64.getEncoder().encodeToString((email + ":password").getBytes());
    }

    //tests

    @Test
    void memberCreatesInvite_andOtherUserJoinsProject() throws Exception {
        // arrange an owner in a project, and a user who is not in it
        String ownerEmail = UUID.randomUUID() + "@test.com";
        String joinerEmail = UUID.randomUUID() + "@test.com";
        UUID ownerId = insertUser(ownerEmail);
        UUID joinerId = insertUser(joinerEmail);
        UUID projectId = insertProjectWithMember(ownerId);

        //owner creates an invite with 1 use
        String body = mockMvc.perform(post("/api/invite_links/create")
                        .header(HttpHeaders.AUTHORIZATION, basicAuth(ownerEmail))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projectId": "%s", "maxUses": 1, "currentUses": 0}
                                """.formatted(projectId)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        UUID inviteId = UUID.fromString(body.replace("\"", ""));

        //the other user accepts it
        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId)
                        .header(HttpHeaders.AUTHORIZATION, basicAuth(joinerEmail)))
                .andExpect(status().isOk());

        //joiner is now a member, and the used-up invite is gone
        Integer memberRows = jdbc.queryForObject(
                "SELECT COUNT(*) FROM project_members WHERE project_id = ? AND user_id = ?",
                Integer.class, projectId, joinerId);
        assertEquals(1, memberRows);

        Integer inviteRows = jdbc.queryForObject(
                "SELECT COUNT(*) FROM invite_links WHERE id = ?",
                Integer.class, inviteId);
        assertEquals(0, inviteRows);
    }
}