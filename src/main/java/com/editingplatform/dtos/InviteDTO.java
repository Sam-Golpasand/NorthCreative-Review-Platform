package com.editingplatform.dtos;

import java.util.UUID;

public record InviteDTO (UUID id, UUID projectId, int maxUses, int currentUses) {
}
