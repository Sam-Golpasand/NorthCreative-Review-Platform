
package com.editingplatform.service;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import java.util.UUID;
import java.nio.charset.StandardCharsets;

import com.editingplatform.model.Note;
import com.editingplatform.model.Status;
import com.editingplatform.repository.NoteRepository;

class NoteDownloadServiceTest {

    @Test
    void checkIfDownloadedNotesReturnValidXMLFormat() {

        // We create a mock class
        NoteRepository noteRepository = mock(NoteRepository.class);
        NoteDownloadService noteDownloadService = new NoteDownloadService(noteRepository);

        // The test note
        UUID projectId = UUID.randomUUID();
        int versionId = 1;

        Note note = new Note();
        note.setTimeStamp(12120);
        note.setNoteDuration(2131);
        note.setComment("meow 1");
        note.setColor("red");
        note.setStatus(Status.ACTIVE);
        note.setPublished(true);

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
        NoteDownloadService service = new NoteDownloadService(noteRepository);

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
}
