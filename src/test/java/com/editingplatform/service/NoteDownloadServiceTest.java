package com.editingplatform.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.UUID;

import org.junit.jupiter.api.Test;


class NoteDownloadServiceTest {

    @Test 
    void checkIfDownloadedNotesReturnValidXMLFormat() {

        NoteDownloadService service = new NoteDownloadService();

        Random r = new Random();

        UUID projectId= UUID.randomUUID();
        int versionId = r.nextInt(100);


        byte[] file = service.downloadNotes(projectId, versionId);
        String fileString = new String(file, StandardCharsets.UTF_8);

        // I'll make better tests when we use the database and have mock database for the tests.
        assertTrue(fileString.contains("<fcpxml version=\"1.11\">"));
        
        assertTrue(fileString.contains("<marker start=\"12120/1000s\" duration=\"2131/1000s\" value=\"meow 1\" note=\"red\"/>"));
        
    }
}