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
class UserIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbc;

    // helpers

    private UUID insertUser(String email, String password, String role) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO users (id, email, password_hash, role) VALUES (?, ?, ?, ?)",
                id, email, "{noop}" + password, role);
        return id;
    }

    private int usersWithEmail(String email) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?",
                Integer.class, email);
    }

    private int loginStatus(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                        .param("username", email)
                        .param("password", password))
                .andReturn().getResponse().getStatus();
    }

    private String createUserJson(String email, String password, String role) {
        return """
                {"email": "%s", "password": "%s", "role": "%s"}
                """.formatted(email, password, role);
    }

    private String randomEmail() {
        return UUID.randomUUID() + "@test.com";
    }

    // tests

    @Test
    void signUp_thenCanLogIn() throws Exception {
        String email = randomEmail();

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createUserJson(email, "Secret123", "EDITOR")))
                .andExpect(status().isOk());

        assertEquals(1, usersWithEmail(email));
        String hash = jdbc.queryForObject("SELECT password_hash FROM users WHERE email = ?",
                String.class, email);
        assertTrue(hash.startsWith("{bcrypt}"));

        assertEquals(200, loginStatus(email, "Secret123"));
        assertEquals(401, loginStatus(email, "WrongPassword"));
    }

    @Test
    void signUpWithInvalidEmail_returns400() throws Exception {
        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createUserJson("not-an-email", "Secret123", "EDITOR")))
                .andExpect(status().isBadRequest());

        assertEquals(0, usersWithEmail("not-an-email"));
    }

    @Test
    void signUpAsAdmin_returns400() throws Exception {
        String email = randomEmail();

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createUserJson(email, "Secret123", "ADMIN")))
                .andExpect(status().isBadRequest());

        assertEquals(0, usersWithEmail(email));
    }

    @Test
    void signUpWithTakenEmail_returns400() throws Exception {
        String email = randomEmail();
        insertUser(email, "password", "EDITOR");

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createUserJson(email, "Secret123", "CUSTOMER")))
                .andExpect(status().isBadRequest());

        assertEquals(1, usersWithEmail(email));
    }

    @Test
    void changePassword_oldStopsWorking_newWorks() throws Exception {
        String email = randomEmail();
        insertUser(email, "OldPassword1", "EDITOR");

        mockMvc.perform(put("/api/user/password")
                        .with(user(email))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"password": "NewPassword1"}
                                """))
                .andExpect(status().isOk());

        assertEquals(401, loginStatus(email, "OldPassword1"));
        assertEquals(200, loginStatus(email, "NewPassword1"));
    }

    @Test
    void notLoggedIn_cannotChangePassword() throws Exception {
        mockMvc.perform(put("/api/user/password")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"password": "NewPassword1"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getCurrent_returnsLoggedInUser_withoutPassword() throws Exception {
        String email = randomEmail();
        UUID id = insertUser(email, "password", "CUSTOMER");

        mockMvc.perform(get("/api/user/get-current").with(user(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void notLoggedIn_cannotGetCurrent() throws Exception {
        mockMvc.perform(get("/api/user/get-current").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void pingEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/api/"))
                .andExpect(status().isOk())
                .andExpect(content().string("We are in jarvis!"));
    }
}
