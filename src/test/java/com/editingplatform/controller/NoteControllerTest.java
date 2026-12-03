package com.editingplatform.controller;

import com.editingplatform.dtos.NoteDTO;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.NoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sends real HTTP requests to NoteController (without starting the whole app)
class NoteControllerTest {

    private NoteService noteService;
    private CurrentUser currentUser;
    private MockMvc mockMvc;

    private final UUID projectId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        noteService = mock(NoteService.class);
        currentUser = mock(CurrentUser.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new NoteController(currentUser, noteService)).build();
    }

    private NoteDTO note(String comment, boolean published) {
        return new NoteDTO(UUID.randomUUID(), comment, 1500.0, 2.0f, "red", published, "Reviewer");
    }

    @Test
    void downloadNotesReturnsAnFcpxmlFile() throws Exception {
        byte[] xml = "<fcpxml></fcpxml>".getBytes(StandardCharsets.UTF_8);
        when(noteService.downloadNotes(projectId, 1)).thenReturn(xml);

        mockMvc.perform(get("/api/projects/{projectId}/versions/1/markers/download", projectId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_XML))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"notes.fcpxml\""))
                .andExpect(content().bytes(xml));
    }

    @Test
    void importNotesReturns201WithNumberOfImportedNotes() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.edl", "text/plain", "TITLE: test".getBytes(StandardCharsets.UTF_8));
        when(noteService.importNotes(eq(projectId), eq(1), any())).thenReturn(3);

        mockMvc.perform(multipart("/api/projects/{projectId}/versions/1/markers/import", projectId).file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imported").value(3));
    }

    @Test
    void importWithWrongFileGives400() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8));
        when(noteService.importNotes(eq(projectId), eq(1), any()))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong file type"));

        mockMvc.perform(multipart("/api/projects/{projectId}/versions/1/markers/import", projectId).file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    void importWithoutFileGives400() throws Exception {
        mockMvc.perform(multipart("/api/projects/{projectId}/versions/1/markers/import", projectId))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(noteService);
    }

    @Test
    void getPublishedReturnsThePublishedNotes() throws Exception {
        when(noteService.getPublishedNotes(projectId, 1)).thenReturn(List.of(note("Cut earlier", true)));

        mockMvc.perform(get("/api/projects/{projectId}/versions/1/notes/published", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].comment").value("Cut earlier"))
                .andExpect(jsonPath("$[0].published").value(true))
                .andExpect(jsonPath("$[0].color").value("red"));
    }

    @Test
    void getUnpublishedReturnsTheUnpublishedNotes() throws Exception {
        when(noteService.getUnpublishedNotes(projectId, 1)).thenReturn(List.of(note("Draft", false)));

        mockMvc.perform(get("/api/projects/{projectId}/versions/1/notes/unpublished", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].comment").value("Draft"))
                .andExpect(jsonPath("$[0].published").value(false));
    }

    @Test
    void submitReturnsNumberOfSubmittedNotes() throws Exception {
        when(noteService.submitNotes(projectId, 1)).thenReturn(2);

        mockMvc.perform(post("/api/projects/{projectId}/versions/1/notes/submit", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.submitted").value(2));
    }
}
