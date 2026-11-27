package com.editingplatform.dtos;

public record NoteDTO(
        String comment,
        double timeStamp,
        String color
) {}