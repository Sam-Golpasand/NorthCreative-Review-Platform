package com.editingplatform.dtos;

import java.util.UUID;

public record NoteDTO(
        UUID id,
        String comment,
        long timeStamp,
        float noteDuration,
        String color,
        boolean published
) {}
