
package com.editingplatform.service;

import com.editingplatform.repository.ProjectRepository;
import com.editingplatform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import java.util.UUID;
import java.nio.charset.StandardCharsets;

import com.editingplatform.dtos.NoteDTO;
import com.editingplatform.model.Note;
import com.editingplatform.model.Status;
import com.editingplatform.repository.NoteRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.editingplatform.model.User;
import com.editingplatform.model.Video;
import com.editingplatform.parser.EdlParser;
import com.editingplatform.parser.XmlParser;
import com.editingplatform.parser.ParsedMarker;
import com.editingplatform.repository.VideoRepository;
import com.editingplatform.security.CurrentUser;

class NoteServiceTest {

    @Test
    void checkIfDownloadedNotesReturnValidXMLFormat() {

        // We create a mock class
        NoteRepository noteRepository = mock(NoteRepository.class);
        NoteServiceImpl noteDownloadService = new NoteServiceImpl(noteRepository, mock(VideoRepository.class), mock(CurrentUser.class), mock(EdlParser.class), mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        // The test note
        UUID projectId = UUID.randomUUID();
        int versionId = 1;

        Note note = new Note();
        note.setTimeStamp(12120);
        note.setNoteDuration(2131);
        note.setComment("meow 1");
        note.setColor("red");
        note.setStatus(Status.ACTIVE);
        note.setPublished(false);

        // Makes the mock repository to return our test note
        when(noteRepository.findExportableNotes(
                projectId, versionId, Status.ACTIVE
        )).thenReturn(List.of(note));

        // Runs the service using the mocked repository
        byte[] file = noteDownloadService.downloadNotes(projectId, versionId);
        String fileString = new String(file, StandardCharsets.UTF_8);

        // The values we test for
        assertTrue(fileString.contains("<fcpxml version=\"1.11\">"));
        assertTrue(fileString.contains(
            "<marker start=\"12120/1000s\" duration=\"2131/1000s\" value=\"meow 1\" note=\"red\"/>"
        ));
    }

    @Test
    void downloadNotesShouldHandleEmptyList() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        NoteServiceImpl service = new NoteServiceImpl(noteRepository, mock(VideoRepository.class), mock(CurrentUser.class), mock(EdlParser.class), mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        UUID projectId = UUID.randomUUID();
        int versionId = 1;

        when(noteRepository.findExportableNotes(
            projectId, versionId, Status.ACTIVE
        )).thenReturn(List.of());

        byte[] file = service.downloadNotes(projectId, versionId);
        String fileString = new String(file, StandardCharsets.UTF_8);

        assertTrue(fileString.contains("<fcpxml version=\"1.11\">"));
        assertFalse(fileString.contains("<marker "));
    }

    @Test
    @SuppressWarnings("unchecked")
    void importNotesSavesOneNotePerMarker() {

        // We create the mock classes
        NoteRepository noteRepository = mock(NoteRepository.class);
        VideoRepository videoRepository = mock(VideoRepository.class);
        CurrentUser currentUser = mock(CurrentUser.class);
        EdlParser edlParser = mock(EdlParser.class);
        NoteServiceImpl service = new NoteServiceImpl(noteRepository, videoRepository, currentUser, edlParser, mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        UUID projectId = UUID.randomUUID();
        int versionId = 1;
        Video video = new Video();
        User user = new User();

        // The fake uploaded file
        MockMultipartFile file = new MockMultipartFile(
                "file", "Timeline 1.edl", "text/plain", "anything".getBytes(StandardCharsets.UTF_8)
        );

        // Makes the mocks return our test data
        when(edlParser.parse(any())).thenReturn(List.of(
                new ParsedMarker(12000, 0f, "blue", "first"),
                new ParsedMarker(15000, 0f, "red", "second")
        ));
        when(videoRepository.findByProject_IdAndVersionNo(projectId, versionId))
                .thenReturn(Optional.of(video));
        when(currentUser.user()).thenReturn(user);

        // Runs the service
        int imported = service.importNotes(projectId, versionId, file);

        // Grabs the list that was passed to saveAll
        ArgumentCaptor<List<Note>> captor = ArgumentCaptor.forClass(List.class);
        verify(noteRepository).saveAll(captor.capture());
        List<Note> saved = captor.getValue();

        // The values we test for
        assertEquals(2, imported);
        assertEquals(2, saved.size());
        assertEquals(12000, saved.get(0).getTimeStamp());
        assertEquals("blue", saved.get(0).getColor());
        assertEquals("first", saved.get(0).getComment());
        assertEquals(video, saved.get(0).getVideo());
        assertEquals(user, saved.get(0).getUser());
        assertEquals(Status.ACTIVE, saved.get(0).getStatus());
        assertTrue(saved.get(0).isPublished());
    }

    @Test
    void importNotesShouldThrow404WhenVideoNotFound() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        VideoRepository videoRepository = mock(VideoRepository.class);
        CurrentUser currentUser = mock(CurrentUser.class);
        EdlParser edlParser = mock(EdlParser.class);
        NoteServiceImpl service = new NoteServiceImpl(noteRepository, videoRepository, currentUser, edlParser, mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        UUID projectId = UUID.randomUUID();
        int versionId = 1;

        MockMultipartFile file = new MockMultipartFile(
                "file", "Timeline 1.edl", "text/plain", "anything".getBytes(StandardCharsets.UTF_8)
        );

        when(edlParser.parse(any())).thenReturn(List.of(
                new ParsedMarker(12000, 0f, "blue", "first")
        ));
        when(videoRepository.findByProject_IdAndVersionNo(projectId, versionId))
                .thenReturn(Optional.empty());

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.importNotes(projectId, versionId, file));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        verify(noteRepository, never()).saveAll(anyList());
    }

    @Test
    void importNotesShouldThrow400OnEmptyFile() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, mock(VideoRepository.class), mock(CurrentUser.class), mock(EdlParser.class), mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        MockMultipartFile file = new MockMultipartFile(
                "file", "Timeline 1.edl", "text/plain", new byte[0]
        );

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.importNotes(UUID.randomUUID(), 1, file));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        verify(noteRepository, never()).saveAll(anyList());
    }

    @Test
    void importNotesShouldThrow400OnWrongFileType() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, mock(VideoRepository.class), mock(CurrentUser.class), mock(EdlParser.class), mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8)
        );

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.importNotes(UUID.randomUUID(), 1, file));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        verify(noteRepository, never()).saveAll(anyList());
    }

    @Test
    void importNotesShouldThrow400WhenParserFails() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        EdlParser edlParser = mock(EdlParser.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, mock(VideoRepository.class), mock(CurrentUser.class), edlParser, mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        MockMultipartFile file = new MockMultipartFile(
                "file", "Timeline 1.edl", "text/plain", "garbage".getBytes(StandardCharsets.UTF_8)
        );

        // Makes the parser fail like it would on a broken file
        when(edlParser.parse(any())).thenThrow(new IllegalArgumentException("No markers found"));

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.importNotes(UUID.randomUUID(), 1, file));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        verify(noteRepository, never()).saveAll(anyList());
    }

    @Test
    @SuppressWarnings("unchecked")
    void importXmlNotesSavesOneNotePerMarker() {

        // We create the mock classes
        NoteRepository noteRepository = mock(NoteRepository.class);
        VideoRepository videoRepository = mock(VideoRepository.class);
        CurrentUser currentUser = mock(CurrentUser.class);
        EdlParser edlParser = mock(EdlParser.class);
        XmlParser xmlParser = mock(XmlParser.class);
        NoteServiceImpl service = new NoteServiceImpl(noteRepository, videoRepository, currentUser, edlParser, xmlParser, mock(ProjectRepository.class), mock(UserRepository.class));

        UUID projectId = UUID.randomUUID();
        int versionId = 1;
        Video video = new Video();
        User user = new User();

        // The fake uploaded file
        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.fcpxml", "application/xml", "anything".getBytes(StandardCharsets.UTF_8)
        );

        // Makes the mocks return our test data
        when(xmlParser.parse(any())).thenReturn(List.of(
                new ParsedMarker(12120, 2131f, "red", "first"),
                new ParsedMarker(15121, 2132f, "blue", "second")
        ));
        when(videoRepository.findByProject_IdAndVersionNo(projectId, versionId))
                .thenReturn(Optional.of(video));
        when(currentUser.user()).thenReturn(user);

        // Runs the service
        int imported = service.importNotes(projectId, versionId, file);

        // Grabs the list that was passed to saveAll
        ArgumentCaptor<List<Note>> captor = ArgumentCaptor.forClass(List.class);
        verify(noteRepository).saveAll(captor.capture());
        List<Note> saved = captor.getValue();

        // The values we test for
        assertEquals(2, imported);
        assertEquals(2, saved.size());
        assertEquals(12120, saved.get(0).getTimeStamp());
        assertEquals(2131f, saved.get(0).getNoteDuration(), 0.01f);
        assertEquals("red", saved.get(0).getColor());
        assertEquals("first", saved.get(0).getComment());
        assertEquals(video, saved.get(0).getVideo());
        assertEquals(user, saved.get(0).getUser());
        assertEquals(Status.ACTIVE, saved.get(0).getStatus());
        assertTrue(saved.get(0).isPublished());

        // The xml parser was used, not the edl parser
        verify(edlParser, never()).parse(any());
    }

    @Test
    void importNotesAcceptsXmlExtension() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        VideoRepository videoRepository = mock(VideoRepository.class);
        CurrentUser currentUser = mock(CurrentUser.class);
        XmlParser xmlParser = mock(XmlParser.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, videoRepository, currentUser, mock(EdlParser.class), xmlParser, mock(ProjectRepository.class), mock(UserRepository.class));

        UUID projectId = UUID.randomUUID();
        int versionId = 1;

        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.xml", "application/xml", "anything".getBytes(StandardCharsets.UTF_8)
        );

        when(xmlParser.parse(any())).thenReturn(List.of(
                new ParsedMarker(1000, 0f, "red", "only one")
        ));
        when(videoRepository.findByProject_IdAndVersionNo(projectId, versionId))
                .thenReturn(Optional.of(new Video()));
        when(currentUser.user()).thenReturn(new User());

        assertEquals(1, service.importNotes(projectId, versionId, file));
    }

    @Test
    void importXmlNotesShouldThrow404WhenVideoNotFound() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        VideoRepository videoRepository = mock(VideoRepository.class);
        XmlParser xmlParser = mock(XmlParser.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, videoRepository, mock(CurrentUser.class), mock(EdlParser.class), xmlParser, mock(ProjectRepository.class), mock(UserRepository.class));

        UUID projectId = UUID.randomUUID();
        int versionId = 1;

        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.fcpxml", "application/xml", "anything".getBytes(StandardCharsets.UTF_8)
        );

        when(xmlParser.parse(any())).thenReturn(List.of(
                new ParsedMarker(1000, 0f, "red", "only one")
        ));
        when(videoRepository.findByProject_IdAndVersionNo(projectId, versionId))
                .thenReturn(Optional.empty());

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.importNotes(projectId, versionId, file));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        verify(noteRepository, never()).saveAll(anyList());
    }

    @Test
    void importXmlNotesShouldThrow400OnEmptyFile() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, mock(VideoRepository.class), mock(CurrentUser.class), mock(EdlParser.class), mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.fcpxml", "application/xml", new byte[0]
        );

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.importNotes(UUID.randomUUID(), 1, file));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        verify(noteRepository, never()).saveAll(anyList());
    }

    @Test
    void importXmlNotesShouldThrow400WhenParserFails() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        XmlParser xmlParser = mock(XmlParser.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, mock(VideoRepository.class), mock(CurrentUser.class), mock(EdlParser.class), xmlParser, mock(ProjectRepository.class), mock(UserRepository.class));

        MockMultipartFile file = new MockMultipartFile(
                "file", "markers.fcpxml", "application/xml", "garbage".getBytes(StandardCharsets.UTF_8)
        );

        // Makes the parser fail like it would on a broken file
        when(xmlParser.parse(any())).thenThrow(new IllegalArgumentException("Malformed XML file"));

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.importNotes(UUID.randomUUID(), 1, file));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        verify(noteRepository, never()).saveAll(anyList());
    }

    // Helper for the publish tests
    private Note note(long timeStamp, String comment, boolean published) {
        User author = new User();
        author.setEmail("ligma@balls.com");

        Note note = new Note();
        note.setTimeStamp(timeStamp);
        note.setNoteDuration(500f);
        note.setColor("red");
        note.setComment(comment);
        note.setStatus(Status.ACTIVE);
        note.setPublished(published);

        note.setUser(author);
        return note;
    }

    @Test
    void getPublishedNotesReturnsNotesAsDTOs() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, mock(VideoRepository.class), mock(CurrentUser.class), mock(EdlParser.class), mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        UUID projectId = UUID.randomUUID();
        int versionId = 1;

        when(noteRepository.findByVideoAndPublished(projectId, versionId, true))
                .thenReturn(List.of(note(1000, "first", true), note(2000, "second", true)));

        List<NoteDTO> result = service.getPublishedNotes(projectId, versionId);

        assertEquals(2, result.size());
        assertEquals(1000, result.get(0).timeStamp());
        assertEquals(500f, result.get(0).noteDuration(), 0.01f);
        assertEquals("red", result.get(0).color());
        assertEquals("first", result.get(0).comment());
        assertTrue(result.get(0).published());
        assertEquals("second", result.get(1).comment());
    }

    @Test
    void getUnpublishedNotesOnlyAsksForCurrentUsersDrafts() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        CurrentUser currentUser = mock(CurrentUser.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, mock(VideoRepository.class), currentUser, mock(EdlParser.class), mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        UUID projectId = UUID.randomUUID();
        int versionId = 1;
        UUID userId = UUID.randomUUID();

        // User has no setId, so we mock it to control the id
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(currentUser.user()).thenReturn(user);
        when(noteRepository.findDrafts(projectId, versionId, userId))
                .thenReturn(List.of(note(1000, "draft", false)));

        List<NoteDTO> result = service.getUnpublishedNotes(projectId, versionId);

        // The repository was asked for the current user's drafts
        verify(noteRepository).findDrafts(projectId, versionId, userId);
        assertEquals(1, result.size());
        assertEquals("draft", result.get(0).comment());
        assertFalse(result.get(0).published());
    }

    @Test
    void submitNotesPublishesAllDrafts() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        CurrentUser currentUser = mock(CurrentUser.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, mock(VideoRepository.class), currentUser, mock(EdlParser.class), mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        UUID projectId = UUID.randomUUID();
        int versionId = 1;
        UUID userId = UUID.randomUUID();

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(currentUser.user()).thenReturn(user);

        Note draft1 = note(1000, "first", false);
        Note draft2 = note(2000, "second", false);
        when(noteRepository.findDrafts(projectId, versionId, userId))
                .thenReturn(List.of(draft1, draft2));

        int submitted = service.submitNotes(projectId, versionId);

        assertEquals(2, submitted);
        assertTrue(draft1.isPublished());
        assertTrue(draft2.isPublished());
    }

    @Test
    void submitNotesReturnsZeroWhenNoDrafts() {

        NoteRepository noteRepository = mock(NoteRepository.class);
        CurrentUser currentUser = mock(CurrentUser.class);
        NoteServiceImpl service = new NoteServiceImpl(
                noteRepository, mock(VideoRepository.class), currentUser, mock(EdlParser.class), mock(XmlParser.class), mock(ProjectRepository.class), mock(UserRepository.class));

        UUID projectId = UUID.randomUUID();
        int versionId = 1;
        UUID userId = UUID.randomUUID();

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(currentUser.user()).thenReturn(user);
        when(noteRepository.findDrafts(projectId, versionId, userId)).thenReturn(List.of());

        assertEquals(0, service.submitNotes(projectId, versionId));
    }
}
