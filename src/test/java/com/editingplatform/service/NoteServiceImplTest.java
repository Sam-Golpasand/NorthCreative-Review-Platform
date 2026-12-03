package com.editingplatform.service;

import com.editingplatform.dtos.NoteDTO;
import com.editingplatform.dtos.ProjectSummaryDTO;
import com.editingplatform.model.Note;
import com.editingplatform.model.Project;
import com.editingplatform.model.Status;
import com.editingplatform.model.User;
import com.editingplatform.model.Video;
import com.editingplatform.parser.EdlParser;
import com.editingplatform.parser.XmlParser;
import com.editingplatform.repository.NoteRepository;
import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.UserRepository;
import com.editingplatform.repository.VideoRepository;
import com.editingplatform.security.CurrentUser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceImplTest {

    @Mock NoteRepository noteRepository;
    @Mock VideoRepository videoRepository;
    @Mock ProjectRepository projectRepository;
    @Mock UserRepository userRepository;
    @Mock CurrentUser currentUser;
    @Mock EdlParser edlParser;
    @Mock XmlParser xmlParser;

    private NoteServiceImpl service;

    private final UUID projectId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();
    private final UUID noteId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        service = new NoteServiceImpl(
                noteRepository,
                videoRepository,
                currentUser,
                edlParser,
                xmlParser,
                projectRepository,
                userRepository);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void createNotePersistsRequestedPublicationStateAndMilliseconds(boolean published) {
        // Arrange
        allowProjectAccess();

        Video video = mock(Video.class);
        User author = mock(User.class);

        when(videoRepository.findByProject_IdAndVersionNo(projectId, 1))
                .thenReturn(Optional.of(video));
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(author));

        NoteDTO request = new NoteDTO(
                null, "Adjust the lighting", 12.5, 10, "#4f46e5", published, null);

        // Act
        service.createNote(projectId, 1, userId, request);

        // Assert: inspect the actual note sent to the repository.
        ArgumentCaptor<Note> captor = ArgumentCaptor.forClass(Note.class);
        verify(noteRepository).save(captor.capture());

        Note saved = captor.getValue();

        assertAll(
                () -> assertEquals("Adjust the lighting", saved.getComment()),
                () -> assertEquals(12500L, saved.getTimeStamp()),
                () -> assertEquals("#4f46e5", saved.getColor()),
                () -> assertEquals(Status.ACTIVE, saved.getStatus()),
                () -> assertEquals(published, saved.isPublished()),
                () -> assertSame(video, saved.getVideo()),
                () -> assertSame(author, saved.getUser()));
    }

    @Test
    void createNoteRejectsUsersOutsideProject() {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.empty());

        NoteDTO request = new NoteDTO(
                null, "Adjust the lighting", 12.5, 10, "#4f46e5", true, null);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.createNote(projectId, 1, userId, request));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void deleteNoteAllowsItsAuthor() {
        allowProjectAccess();
        arrangeNote(userId, projectId, 1);

        service.deleteNote(projectId, 1, userId, noteId);

        verify(noteRepository).deleteById(noteId);
    }

    @Test
    void deleteNoteRejectsAnotherAuthor() {
        allowProjectAccess();
        arrangeNote(UUID.randomUUID(), projectId, 1);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.deleteNote(projectId, 1, userId, noteId));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(noteRepository, never()).deleteById(any(UUID.class));
    }

    @Test
    void deleteNoteRejectsNoteFromAnotherProject() {
        allowProjectAccess();
        arrangeNote(userId, UUID.randomUUID(), 1);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.deleteNote(projectId, 1, userId, noteId));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(noteRepository, never()).deleteById(any(UUID.class));
    }

    private void allowProjectAccess() {
        when(projectRepository.getProjectForUser(projectId, userId))
                .thenReturn(Optional.of(
                        new ProjectSummaryDTO(projectId, "Test project", 1)));
    }

    private void arrangeNote(
            UUID authorId,
            UUID actualProjectId,
            int versionNo) {

        Project project = mock(Project.class);
        Video video = mock(Video.class);
        User author = mock(User.class);

        when(project.getId()).thenReturn(actualProjectId);
        when(video.getProject()).thenReturn(project);

        // These values are only read after the project check passes.
        if (actualProjectId.equals(projectId)) {
            when(video.getVersionNo()).thenReturn(versionNo);
            when(author.getId()).thenReturn(authorId);
        }

        Note note = new Note();
        note.setVideo(video);
        note.setUser(author);

        when(noteRepository.findById(noteId))
                .thenReturn(Optional.of(note));
    }
}