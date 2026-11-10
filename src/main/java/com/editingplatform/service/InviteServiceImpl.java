package com.editingplatform.service;

import com.editingplatform.dtos.InviteDTO;
import com.editingplatform.model.Invite;
import com.editingplatform.repository.InviteRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class InviteServiceImpl implements InviteService{

    private InviteRepository inviteRepository;

    public InviteServiceImpl(InviteRepository inviteRepository) {
        this.inviteRepository = inviteRepository;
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
    public Boolean updateInviteUsage(UUID id, Boolean shouldDelete) {
        Optional<Invite> inviteEntityOptional = inviteRepository.findById(id);
        if (inviteEntityOptional.isEmpty()) {
            return false;
        }
        Invite inviteEntity = inviteEntityOptional.orElseThrow();
        inviteEntity.setCurrentUses(inviteEntity.getCurrentUses() + 1);
        inviteRepository.save(inviteEntity);
        if (shouldDelete) {
            if (inviteEntity.getCurrentUses() >= inviteEntity.getMaxUses()) {
                deleteInvite(id);
            }
        }
        return true;
    }
}
