package com.editingplatform.dtos;

import java.util.UUID;

public record CreateNoteRequest(
        UUID videoId,
        String comment,
        double timeStamp,
        String color
) {}