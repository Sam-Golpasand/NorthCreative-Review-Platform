package com.editingplatform.controller;

import com.editingplatform.model.Role;
import com.editingplatform.model.User;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests GET /api/user/get-current (the part of UserController that UserControllerTest does not cover)
class UserControllerGetCurrentTest {

    private CurrentUser currentUser;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        currentUser = mock(CurrentUser.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                new UserController(mock(UserService.class), currentUser, null)).build();
    }

    @Test
    void getCurrentReturnsTheLoggedInUserWithoutPassword() throws Exception {
        User user = new User();
        user.setEmail("editor@example.com");
        user.setPassword("{bcrypt}$2a$10$secrethash");
        user.setRole(Role.EDITOR);
        when(currentUser.user()).thenReturn(user);

        mockMvc.perform(get("/api/user/get-current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("editor@example.com"))
                .andExpect(jsonPath("$.role").value("EDITOR"))
                .andExpect(jsonPath("$.password").doesNotExist()); // the password hash must never be sent
    }

    @Test
    void getCurrentGives401WhenNotLoggedIn() throws Exception {
        when(currentUser.user()).thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        mockMvc.perform(get("/api/user/get-current"))
                .andExpect(status().isUnauthorized());
    }
}
