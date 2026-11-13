package com.editingplatform.controller;

import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.InviteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.editingplatform.dtos.InviteDTO;
import com.editingplatform.model.Invite;
import org.springframework.http.MediaType;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

// starts small springboot app only containing this controller
@WebMvcTest(InviteController.class)
//this turns of spring security
@AutoConfigureMockMvc(addFilters = false)
class InviteControllerTest {

    // fake http client spring autowires
    @Autowired MockMvc mockMvc;

    @MockitoBean InviteService inviteService;
    @MockitoBean CurrentUser currentUser;

    @Test
    void accept_returns200_whenInviteAccepted() throws Exception {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(currentUser.id()).thenReturn(userId);

        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId))
                .andExpect(status().isOk())
                .andExpect(content().string("Joined project"));

        verify(inviteService).acceptInvite(inviteId, userId);
    }

    @Test
    void accept_returns410_whenGONEThrown() throws Exception {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(currentUser.id()).thenReturn(userId);
        doThrow(new ResponseStatusException(HttpStatus.GONE, "Invite has no uses left")).when(inviteService).acceptInvite(inviteId, userId);

        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId))
                .andExpect(status().isGone())
                .andExpect(status().reason("Invite has no uses left"));

        verify(inviteService).acceptInvite(inviteId, userId);

    }

    @Test
    void accept_returns404_whenInviteMissing() throws Exception {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(currentUser.id()).thenReturn(userId);
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Invite not found"))
                .when(inviteService).acceptInvite(inviteId, userId);

        mockMvc.perform(post("/api/invite_links/{id}/accept", inviteId))
                .andExpect(status().isNotFound())
                .andExpect(status().reason("Invite not found"));
    }

    @Test
    void create_returns200AndId() throws Exception {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        when(currentUser.id()).thenReturn(userId);

        Invite invite = mock(Invite.class);
        when(invite.getId()).thenReturn(inviteId);
        when(inviteService.createInvite(any(InviteDTO.class), eq(userId))).thenReturn(invite);

        mockMvc.perform(post("/api/invite_links/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projectId": "%s", "maxUses": 3, "currentUses": 0}
                                """.formatted(projectId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(inviteId.toString()));

        verify(inviteService).createInvite(new InviteDTO(null, projectId, 3, 0), userId);
    }

    @Test
    void create_returns403_whenUserNotMember() throws Exception {
        UUID userId = UUID.randomUUID();
        when(currentUser.id()).thenReturn(userId);
        when(inviteService.createInvite(any(InviteDTO.class), eq(userId)))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN));

        mockMvc.perform(post("/api/invite_links/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projectId": "%s", "maxUses": 3, "currentUses": 0}
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_returns400_whenMaxUsesInvalid() throws Exception {
        UUID userId = UUID.randomUUID();
        when(currentUser.id()).thenReturn(userId);
        when(inviteService.createInvite(any(InviteDTO.class), eq(userId)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/api/invite_links/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projectId": "%s", "maxUses": 0, "currentUses": 0}
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void delete_returns200() throws Exception {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(currentUser.id()).thenReturn(userId);

        mockMvc.perform(delete("/api/invite_links/{id}/delete", inviteId))
                .andExpect(status().isOk())
                .andExpect(content().string("Invite link successfully deleted"));

        verify(inviteService).deleteInvite(inviteId, userId);
    }

    @Test
    void delete_returns403_whenUserNotMember() throws Exception {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(currentUser.id()).thenReturn(userId);
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN))
                .when(inviteService).deleteInvite(inviteId, userId);

        mockMvc.perform(delete("/api/invite_links/{id}/delete", inviteId))
                .andExpect(status().isForbidden());
    }

    @Test
    void delete_returns404_whenInviteMissing() throws Exception {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(currentUser.id()).thenReturn(userId);
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND))
                .when(inviteService).deleteInvite(inviteId, userId);

        mockMvc.perform(delete("/api/invite_links/{id}/delete", inviteId))
                .andExpect(status().isNotFound());
    }

    @Test
    void get_returnsInviteJson() throws Exception {
        UUID inviteId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        when(inviteService.getInviteById(inviteId))
                .thenReturn(new InviteDTO(inviteId, projectId, 5, 2));

        mockMvc.perform(get("/api/invite_links/{id}", inviteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(inviteId.toString()))
                .andExpect(jsonPath("$.projectId").value(projectId.toString()))
                .andExpect(jsonPath("$.maxUses").value(5))
                .andExpect(jsonPath("$.currentUses").value(2));
    }

    @Test
    void get_returns400_whenInviteMissing() throws Exception {
        UUID inviteId = UUID.randomUUID();
        when(inviteService.getInviteById(inviteId)).thenReturn(null);

        mockMvc.perform(get("/api/invite_links/{id}", inviteId))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invite by that id does not exist"));
    }

    @Test
    void get_returns400_whenIdIsNotUuid() throws Exception {
        mockMvc.perform(get("/api/invite_links/not-a-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inviteService);
    }

    @Test
    void isValid_returnsTrue() throws Exception {
        UUID inviteId = UUID.randomUUID();
        when(inviteService.getIsInviteValid(inviteId)).thenReturn(true);

        mockMvc.perform(get("/api/invite_links/{id}/isValid", inviteId))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void isValid_returnsFalse() throws Exception {
        UUID inviteId = UUID.randomUUID();
        when(inviteService.getIsInviteValid(inviteId)).thenReturn(false);

        mockMvc.perform(get("/api/invite_links/{id}/isValid", inviteId))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

}