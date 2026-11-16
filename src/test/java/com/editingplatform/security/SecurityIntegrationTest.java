package com.editingplatform.security;

import com.editingplatform.model.Role;
import com.editingplatform.model.User;
import com.editingplatform.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:security_integration_test;DB_CLOSE_DELAY=-1",
        "spring.sql.init.mode=always",
        "spring.jpa.hibernate.ddl-auto=none"
})

@AutoConfigureMockMvc 
@Transactional
class SecurityIntegrationTest {

    private static final String PASSWORD = "TestPassword123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder encoder;


    @Test
    void validCredentialsShouldAuthenticate() throws Exception {
        String email = uniqueEmail("valid");
        saveUser(email, Role.CUSTOMER);

        MockHttpSession session = login(email, PASSWORD);

        mockMvc.perform(get("/api/projects").session(session))
                .andExpect(status().isOk());
    }

    @Test
    void wrongPasswordShouldBeRejected() throws Exception {
        String email = uniqueEmail("wrong-password");
        saveUser(email, Role.CUSTOMER);

        mockMvc.perform(post("/api/auth/login")
                        .param("username", email)
                        .param("password", "WrongPassword123"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unknownUserShouldBeRejected() throws Exception {
        String email = uniqueEmail("unknown");

        mockMvc.perform(post("/api/auth/login")
                        .param("username", email)
                        .param("password", PASSWORD))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unauthenticatedUserShouldNotAccessProjects() throws Exception {
        mockMvc.perform(get("/api/projects")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    // Might have to change this depending on our db design 
    @Test
    void authenticatedUserShouldAccessProjects() throws Exception {
        String email = uniqueEmail("project-member");
        User customer = saveUser(email, Role.CUSTOMER);
        UUID projectId = UUID.randomUUID();

        jdbcTemplate.update(
                "INSERT INTO projects (id, title, created_by) VALUES (?, ?, ?)",
                projectId, "Security test project", customer.getId());
        jdbcTemplate.update(
                "INSERT INTO project_members (project_id, user_id) VALUES (?, ?)",
                projectId, customer.getId());

        MockHttpSession session = login(email, PASSWORD);

        mockMvc.perform(get("/api/projects").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(projectId.toString()))
                .andExpect(jsonPath("$[0].title").value("Security test project"));
    }

    @Test
    void nonAdminShouldNotDeleteUsers() throws Exception {
        String email = uniqueEmail("not-admin");
        saveUser(email, Role.CUSTOMER);
        User target = saveUser(uniqueEmail("target"), Role.CUSTOMER);

        MockHttpSession session = login(email, PASSWORD);

        mockMvc.perform(delete("/api/user/delete/{id}", target.getId())
                        .session(session))
                .andExpect(status().isForbidden());

        assertTrue(userRepository.existsById(target.getId()));
    }

    @Test
    void adminShouldBeAllowedToDeleteUsers() throws Exception {
        String email = uniqueEmail("admin");
        saveUser(email, Role.ADMIN);
        User target = saveUser(uniqueEmail("delete-me"), Role.CUSTOMER);

        MockHttpSession session = login(email, PASSWORD);

        mockMvc.perform(delete("/api/user/delete/{id}", target.getId())
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string("User successfully deleted"));

        userRepository.flush();
        assertFalse(userRepository.existsById(target.getId()));
    }

    // Helper function taht saves a user
    private User saveUser(String email, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(encoder.encode(PASSWORD));
        user.setRole(role);
        return userRepository.saveAndFlush(user);
    }

    // Helper funtion that makes a uniq meail
    private String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@example.com";
    }

    // Helper function that does login
    private MockHttpSession login(String email, String password) throws Exception {
    MvcResult result = mockMvc.perform(post("/api/auth/login")
                    .param("username", email)
                    .param("password", password))
            .andExpect(status().isOk())
            .andReturn();

    HttpSession session = result.getRequest().getSession(false);

    assertNotNull(session);

    return (MockHttpSession) session;
}

}