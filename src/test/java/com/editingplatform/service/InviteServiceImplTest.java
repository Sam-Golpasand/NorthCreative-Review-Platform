package com.editingplatform.service;

import com.editingplatform.dtos.InviteDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.model.Invite;
import com.editingplatform.model.Project;
import com.editingplatform.model.User;
import com.editingplatform.repository.InviteRepository;
import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InviteServiceImplTest {

    @Mock InviteRepository inviteRepository;
    @Mock UserRepository userRepository;
    @Mock ProjectRepository projectRepository;

    @InjectMocks InviteServiceImpl inviteService;

    // helpers

    private Invite invite(Project project, int maxUses, int currentUses) {
        Invite invite = new Invite();
        invite.setProject(project);
        invite.setMaxUses(maxUses);
        invite.setCurrentUses(currentUses);
        return invite;
    }

    private void userIsMember(UUID projectId, UUID userId) {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(new ProjectSummaryDTO(projectId, "Test", null)));
    }

    // createInvite

    @Test
    void createInvite_savesInviteWithProjectAndMaxUses_whenUserIsMember() {
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Project project = new Project();
        InviteDTO dto = new InviteDTO(null, projectId, 3, 0);

        userIsMember(projectId, userId);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(inviteRepository.save(any(Invite.class))).thenAnswer(call -> call.getArgument(0));

        Invite result = inviteService.createInvite(dto, userId);

        assertSame(project, result.getProject());
        assertEquals(3, result.getMaxUses());
        assertEquals(0, result.getCurrentUses());
    }

    @Test
    void createInvite_throwsBadRequest_whenMaxUsesBelowOne() {
        InviteDTO dto = new InviteDTO(null, UUID.randomUUID(), 0, 0);

        var ex = assertThrows(ResponseStatusException.class,
                () -> inviteService.createInvite(dto, UUID.randomUUID()));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(inviteRepository, never()).save(any());
    }

    @Test
    void createInvite_throwsForbidden_whenUserNotMember() {
        InviteDTO dto = new InviteDTO(null, UUID.randomUUID(), 3, 0);

        var ex = assertThrows(ResponseStatusException.class,
                () -> inviteService.createInvite(dto, UUID.randomUUID()));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(inviteRepository, never()).save(any());
    }

    @Test
    void createInvite_throwsNotFound_whenProjectMissing() {
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        InviteDTO dto = new InviteDTO(null, projectId, 3, 0);

        userIsMember(projectId, userId);

        var ex = assertThrows(ResponseStatusException.class,
                () -> inviteService.createInvite(dto, userId));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(inviteRepository, never()).save(any());
    }

    // deleteInvite

    @Test
    void deleteInvite_deletes_whenUserIsMember() {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = new Project();
        Invite invite = invite(project, 3, 0);

        when(inviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));
        userIsMember(project.getId(), userId);

        inviteService.deleteInvite(inviteId, userId);

        verify(inviteRepository).delete(invite);
    }

    @Test
    void deleteInvite_throwsNotFound_whenInviteMissing() {
        var ex = assertThrows(ResponseStatusException.class,
                () -> inviteService.deleteInvite(UUID.randomUUID(), UUID.randomUUID()));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(inviteRepository, never()).delete(any());
    }

    @Test
    void deleteInvite_throwsForbidden_whenUserNotMember() {
        UUID inviteId = UUID.randomUUID();
        Invite invite = invite(new Project(), 3, 0);

        when(inviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));

        var ex = assertThrows(ResponseStatusException.class,
                () -> inviteService.deleteInvite(inviteId, UUID.randomUUID()));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(inviteRepository, never()).delete(any());
    }

    // updateUses

    @Test
    void updateUses_savesAndReturnsInvite() {
        Invite invite = invite(new Project(), 3, 1);
        when(inviteRepository.save(invite)).thenReturn(invite);

        Invite result = inviteService.updateUses(invite);

        assertSame(invite, result);
        verify(inviteRepository).save(invite);
    }

    //getInviteById

    @Test
    void getInviteById_returnsDto_whenInviteExists() {
        UUID inviteId = UUID.randomUUID();
        Project project = new Project();
        Invite invite = invite(project, 5, 2);

        when(inviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));

        InviteDTO dto = inviteService.getInviteById(inviteId);

        assertNotNull(dto);
        assertEquals(project.getId(), dto.projectId());
        assertEquals(5, dto.maxUses());
        assertEquals(2, dto.currentUses());
    }

    @Test
    void getInviteById_returnsNull_whenInviteMissing() {
        assertNull(inviteService.getInviteById(UUID.randomUUID()));
    }

    //getIsInviteValid

    @Test
    void getIsInviteValid_returnsTrue_whenUsesLeft() {
        UUID inviteId = UUID.randomUUID();
        when(inviteRepository.findById(inviteId)).thenReturn(Optional.of(invite(new Project(), 3, 2)));

        assertTrue(inviteService.getIsInviteValid(inviteId));
    }

    @Test
    void getIsInviteValid_returnsFalse_whenNoUsesLeft() {
        UUID inviteId = UUID.randomUUID();
        when(inviteRepository.findById(inviteId)).thenReturn(Optional.of(invite(new Project(), 3, 3)));

        assertFalse(inviteService.getIsInviteValid(inviteId));
    }

    @Test
    void getIsInviteValid_returnsFalse_whenInviteMissing() {
        assertFalse(inviteService.getIsInviteValid(UUID.randomUUID()));
    }

    // acceptInvite

    @Test
    void acceptInvite_addsUserAndDeletesInvite_whenLastUseIsTaken() {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = new Project();
        User user = new User();
        Invite invite = invite(project, 1, 0);

        when(inviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        inviteService.acceptInvite(inviteId, userId);

        assertTrue(project.getUsers().contains(user));
        assertEquals(1, invite.getCurrentUses());
        verify(inviteRepository).delete(invite);
    }

    @Test
    void acceptInvite_addsUserAndKeepsInvite_whenUsesStillLeft() {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = new Project();
        User user = new User();
        Invite invite = invite(project, 2, 0);

        when(inviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        inviteService.acceptInvite(inviteId, userId);

        assertTrue(project.getUsers().contains(user));
        assertEquals(1, invite.getCurrentUses());
        verify(inviteRepository, never()).delete(any());
    }

    @Test
    void acceptInvite_doesNotUseInvite_whenUserAlreadyMember() {
        UUID inviteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = new Project();
        User user = new User();
        project.getUsers().add(user);
        Invite invite = invite(project, 1, 0);

        when(inviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        inviteService.acceptInvite(inviteId, userId);

        assertEquals(0, invite.getCurrentUses());
        verify(inviteRepository, never()).delete(any());
    }

    @Test
    void acceptInvite_throwsGone_whenNoUsesLeft() {
        UUID inviteId = UUID.randomUUID();
        Invite invite = invite(new Project(), 1, 1);

        when(inviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));

        var ex = assertThrows(ResponseStatusException.class,
                () -> inviteService.acceptInvite(inviteId, UUID.randomUUID()));

        assertEquals(HttpStatus.GONE, ex.getStatusCode());
        verify(inviteRepository, never()).delete(any());
    }

    @Test
    void acceptInvite_throwsNotFound_whenInviteMissing() {
        var ex = assertThrows(ResponseStatusException.class,
                () -> inviteService.acceptInvite(UUID.randomUUID(), UUID.randomUUID()));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void acceptInvite_throwsNotFound_whenUserMissing() {
        UUID inviteId = UUID.randomUUID();
        Project project = new Project();
        Invite invite = invite(project, 3, 0);

        when(inviteRepository.findById(inviteId)).thenReturn(Optional.of(invite));

        var ex = assertThrows(ResponseStatusException.class,
                () -> inviteService.acceptInvite(inviteId, UUID.randomUUID()));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertTrue(project.getUsers().isEmpty());
        assertEquals(0, invite.getCurrentUses());
    }
}