package com.editingplatform.service;

import com.editingplatform.dtos.InviteDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.model.Invite;
import com.editingplatform.model.Project;
import com.editingplatform.model.User;
import com.editingplatform.repository.InviteRepository;
import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Service
public class InviteServiceImpl implements InviteService{

    private final InviteRepository inviteRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public InviteServiceImpl(InviteRepository inviteRepository, UserRepository userRepository, ProjectRepository projectRepository) {
        this.inviteRepository = inviteRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    public Invite createInvite(InviteDTO inviteDTO, UUID userId) {
        if (inviteDTO.maxUses() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Max uses for invite has to be at least 1");
        }
        if (!isUserConnectedToTheProject(inviteDTO.projectId(), userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User cant create invite to a project they arent connected to");
        }
        Invite inviteEntity = new Invite();
        inviteEntity.setProject(projectRepository.findById(inviteDTO.projectId()).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Project not found"
        )));
        inviteEntity.setMaxUses(inviteDTO.maxUses());
        return inviteRepository.save(inviteEntity);
    }

    @Override
    public void deleteInvite(UUID inviteId, UUID userId) {
        Optional<Invite> inviteOptional = inviteRepository.findById(inviteId);
        Invite invite = inviteOptional.orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Invite not found"));
        if (!isUserConnectedToTheProject(invite.getProject().getId(), userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User cant delete invite to a project they arent connected to");
        }
        inviteRepository.delete(invite);
    }

    @Override
    public Invite updateUses(Invite invite) {
        return inviteRepository.save(invite);
    }

    @Override
    public InviteDTO getInviteById(UUID id) {
        Optional<Invite> inviteEntityOptional = inviteRepository.findById(id);
        if (inviteEntityOptional.isPresent()) {
            Invite inviteEntity = inviteEntityOptional.orElseThrow();
            return new InviteDTO(inviteEntity.getId(), inviteEntity.getProject().getId(),
                    inviteEntity.getMaxUses(), inviteEntity.getCurrentUses());
        }
        else {
            return null;
        }
    }

    @Override
    public Boolean getIsInviteValid(UUID id) {
        Optional<Invite> inviteEntityOptional = inviteRepository.findById(id);
        if (inviteEntityOptional.isEmpty()) {
            return false;
        }
        Invite inviteEntity = inviteEntityOptional.orElseThrow();
        return inviteEntity.getCurrentUses() < inviteEntity.getMaxUses();
    }

    @Override
    @Transactional
    public void acceptInvite(UUID inviteId, UUID userId) {
        Invite invite = inviteRepository.findById(inviteId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invite not found"));

        if (invite.getCurrentUses() >= invite.getMaxUses()) {
            throw new ResponseStatusException(HttpStatus.GONE, "Invite has no uses left");
        }

        User user = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Project project = invite.getProject();
        boolean userNotAlreadyAdded = project.getUsers().add(user);

        if (userNotAlreadyAdded) {
            invite.setCurrentUses(invite.getCurrentUses() + 1);
            if (invite.getCurrentUses() >= invite.getMaxUses()) {
                inviteRepository.delete(invite);
            }
        }
    }

    private boolean isUserConnectedToTheProject(UUID projectId, UUID userId) {

        Optional<ProjectSummaryDTO> optionalDTO = projectRepository.getProjectForUser(projectId, userId);
        return optionalDTO.isPresent();

    }
}
