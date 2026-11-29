package com.editingplatform.dtos;

import java.util.UUID;

public record NoteDTO(UUID id, long timeStamp, float noteDuration,
                      String color, String comment, boolean published) {
}
