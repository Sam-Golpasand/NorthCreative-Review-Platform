package com.editingplatform.service;

import com.editingplatform.dtos.NoteDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface NoteService {
    byte[] downloadNotes(UUID projectId, int versionId);
    int importNotes(UUID projectId, int versionId, MultipartFile file);
    void deleteNote(UUID projectId, int versionNo, UUID userId, UUID noteId);
    void createNote(UUID projectId, int versionNo, UUID userId, NoteDTO request);
    List<NoteDTO> getNotes(UUID projectId, int versionNo);
}