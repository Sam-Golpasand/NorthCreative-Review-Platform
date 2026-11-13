package com.editingplatform.service;

import com.editingplatform.dtos.InviteDTO;
import com.editingplatform.model.Invite;

import java.util.UUID;

public interface InviteService {
    Invite createInvite(InviteDTO invite, UUID userId);
    void deleteInvite(UUID inviteId, UUID userId);
    Invite updateUses(Invite invite);
    InviteDTO getInviteById(UUID id);
    Boolean getIsInviteValid(UUID id);
    void acceptInvite(UUID inviteId, UUID userId);
}
