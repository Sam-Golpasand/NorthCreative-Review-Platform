package com.editingplatform.service;

import com.editingplatform.dtos.InviteDTO;
import com.editingplatform.model.Invite;
import com.editingplatform.model.Project;
import com.editingplatform.model.User;
import com.editingplatform.repository.InviteRepository;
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

    public InviteServiceImpl(InviteRepository inviteRepository, UserRepository userRepository) {
        this.inviteRepository = inviteRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Invite createInvite(Invite invite) {
        return inviteRepository.save(invite);
    }

    @Override
    public void deleteInvite(UUID id) {
        inviteRepository.deleteById(id);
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
        project.getUsers().add(user);

        invite.setCurrentUses(invite.getCurrentUses() + 1);
        if (invite.getCurrentUses() >= invite.getMaxUses()) {
            inviteRepository.delete(invite);
        }
    }
}
