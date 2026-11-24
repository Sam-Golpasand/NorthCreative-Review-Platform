package com.editingplatform.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface NoteService {
    byte[] downloadNotes(UUID projectId, int versionId);
    int importNotes(UUID projectId, int versionId, MultipartFile file);
}
