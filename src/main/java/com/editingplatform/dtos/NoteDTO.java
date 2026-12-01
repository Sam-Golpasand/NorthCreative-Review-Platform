package com.editingplatform.dtos;

import java.util.UUID;

public record NoteDTO(
        UUID id,
        String comment,
        double timeStamp,
        float noteDuration,
        String color,
        boolean published,
        String authorName
) {}