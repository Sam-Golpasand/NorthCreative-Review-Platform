package com.editingplatform.service;

import com.editingplatform.dtos.InviteDTO;
import com.editingplatform.model.Invite;

import java.util.UUID;

public interface InviteService {
    Invite createInvite(Invite invite);
    void deleteInvite(UUID id);
    Invite updateUses(Invite invite);
    InviteDTO getInviteById(UUID id);
    Boolean getIsInviteValid(UUID id);
    Boolean updateInviteUsage(UUID id, Boolean shouldDelete);
}
