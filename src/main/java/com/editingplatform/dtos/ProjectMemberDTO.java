package com.editingplatform.dtos;

import com.editingplatform.model.Role;
import java.util.UUID;

public record ProjectMemberDTO(
        UUID id,
        String email,
        Role role
) {}