package com.editingplatform.controller;

import com.editingplatform.EditingplatformApplication;
import com.editingplatform.model.Role;
import com.editingplatform.model.User;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest {
    private UserService userService;
    private CurrentUser currentUser;
    private EditingplatformApplication editingplatformApplication;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService, currentUser, editingplatformApplication)).build();
    }

    @Test
    void createUserShouldReturn200() throws Exception {
        String requestBody = """
                {"email":"customer@example.com",
                "password":"Password123",
                "role":"CUSTOMER"}
                """;

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().string("User created successfully"));

        // Capture the User created by Spring's JSON.
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService, times(1)).createUser(userCaptor.capture());
        assertEquals("customer@example.com", userCaptor.getValue().getEmail());
        assertEquals("Password123", userCaptor.getValue().getPassword());
        assertEquals(Role.CUSTOMER, userCaptor.getValue().getRole());
    }

    @Test
    void createUserShouldReturn400() throws Exception {
        when(userService.createUser(any(User.class)))
                .thenThrow(new IllegalArgumentException("Invalid email address"));

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"invalidemail","password":"Password123","role":"CUSTOMER"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid email address"));

        verify(userService, times(1)).createUser(any(User.class));
    }

    @Test
    void deleteUserShouldReturn200() throws Exception {
        UUID userId = UUID.randomUUID();

        mockMvc.perform(delete("/api/user/delete/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(content().string("User successfully deleted"));

        verify(userService, times(1)).deleteUser(userId);
    }

    @Test
    void deleteUserShouldReturn400() throws Exception {
        UUID userId = UUID.randomUUID();

        // deleteUser() returns void, so Mockito uses doThrow() rather than when().
        doThrow(new IllegalArgumentException("User not found"))
                .when(userService).deleteUser(userId);

        mockMvc.perform(delete("/api/user/delete/{id}", userId))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("User not found"));

        verify(userService, times(1)).deleteUser(userId);
    }

    @Test
    void changePasswordShouldReturn200() throws Exception {
        String email = "customer@example.com";
        var authentication = new UsernamePasswordAuthenticationToken(email, "ignored");

        mockMvc.perform(put("/api/user/password")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"password":"NewPassword456"}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("Password changed"));

        verify(userService, times(1)).changePassword(email, "NewPassword456");
    }

    @Test
    void changePasswordShouldReturn400() throws Exception {
        String email = "customer@example.com";
        var authentication = new UsernamePasswordAuthenticationToken(email, "ignored");

        doThrow(new IllegalArgumentException("Invalid password"))
                .when(userService).changePassword(email, "bad");

        mockMvc.perform(put("/api/user/password")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"password":"bad"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid password"));

        verify(userService, times(1)).changePassword(email, "bad");
    }

    @Test
    void changePasswordShouldUseAuthenticatedEmail() throws Exception {
        String loggedInEmail = "owner@example.com";
        String emailFromBody = "someoneelse@example.com";
        var authentication = new UsernamePasswordAuthenticationToken(loggedInEmail, "ignored");

        mockMvc.perform(put("/api/user/password")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"someoneelse@example.com",
                                "password":"NewPassword456"}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("Password changed"));

        // Checks if loggedInEmail calls changePassword        
        verify(userService, times(1)).changePassword(loggedInEmail, "NewPassword456");

        // Checks if loggedInEmail never calls changePassword by using a different email      
        verify(userService, never()).changePassword(eq(emailFromBody), anyString());
    }
}