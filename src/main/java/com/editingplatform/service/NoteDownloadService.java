package com.editingplatform.service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.editingplatform.model.Note;
import com.editingplatform.model.Status;

// TO Sam: Implement the connection to the .edl file generator here

@Service 
public class NoteDownloadService {


    public byte[] downloadNotes(UUID projectId, UUID versionID) {
        // List<Note> notes = markerRepository.findMarkersByProjectAndVersion(projectId, versionID);

        // TODO remove this once notes are in database
        List<Note> notes = List.of(
            createDummyNote(12120, 2131, "meow 1", "red"),
            createDummyNote(15121, 2132, "Meowwwzas", "blue"),
            createDummyNote(18122, 2133, "mew mew mew", "green"),
            createDummyNote(25324, 23421, "Nyaaa~", "purple")
        );

        // We can make a switch statement for the next user stories. 
        // String edl = toEdl(notes);
        String edl = toXml(notes);

        byte[] blob = edl.getBytes(StandardCharsets.UTF_8);
        
        return blob;
    }
    
    // TODO also remove this after.
    private Note createDummyNote(long timestampMs, long durationMs, String comment, String color) {
        Note note = new Note();
        note.setTimeStamp(timestampMs);
        note.setNoteDuration(durationMs);
        note.setComment(comment);
        note.setColor(color);
        note.setStatus(Status.ACTIVE);
        note.setPublished(true);
        return note;
    }
    
    private String msToString(long ms) {
    
        long seconds = ms / 1000; 
        int minutes = (int)seconds / 60;
        int hours = (minutes / 60) + 1;
        int remainingMinutes = minutes % 60;
        int remainingSeconds = (int)seconds % 60; 
    
        return String.format("%02d:%02d:%02d", hours, remainingMinutes, remainingSeconds);
    }


    private String toXml(List<Note> notes) {
            StringWriter stringWriter = new StringWriter();
    
            try (PrintWriter writer = new PrintWriter(stringWriter)) {
                writer.print("""
                    <?xml version="1.0" encoding="UTF-8"?>
                    <!DOCTYPE fcpxml>
                    <fcpxml version="1.11">
                        <resources>
                            <!-- A generic 1080p format is required to instantiate a sequence -->
                            <format id="r1" name="FFVideoFormat1080p24" frameDuration="100/2400s" width="1920" height="1080"/>
                        </resources>
                        <library>
                            <event name="Imported Markers Event">
                                <project name="Marker Sequence">
                                    <sequence format="r1">
                                        <spine>
                                            <!-- A 24-hour gap clip to hold all the markers -->
                                            <gap name="Marker Track" offset="0s" duration="86400s" start="0s">
                    """);
    
                for (Note note : notes) {
                    // Convert milliseconds to FCPX rational time format
                    long durationMs = Math.round(note.getNoteDuration());
                    String start = note.getTimeStamp() + "/1000s";
                    
                    String duration = durationMs + "/1000s";
                    
                    
                    writer.print(String.format(
                        "                                            <marker start=\"%s\" duration=\"%s\" value=\"%s\" note=\"%s\"/>\n", 
                        start, duration, note.getComment(), note.getColor()
                    ));
                }
    
                writer.print("""
                                            </gap>
                                        </spine>
                                    </sequence>
                                </project>
                            </event>
                        </library>
                    </fcpxml>
                    """);
                
            } catch (Exception e) {
                System.out.println("There was an error when creating the XML file: " + e);
            }
    
            return stringWriter.toString();
        }


    private String toEdl(List<Note> notes) {

        StringWriter stringWriter = new StringWriter();

        try (PrintWriter writer = new PrintWriter(stringWriter)) {
            

            writer.print("""
                TITLE: Doesn't matter i think
                FCM: NON-DROP FRAME
                
                """);

            for (int i = 0; i < notes.size(); i++) {

                String index = "";
                int fakei = i + 1;
                
                if (fakei < 10) {
                   index = "00" + fakei; 
                } else if (fakei < 100) {
                    index = "0" + fakei;
                } else {
                    index = "" + fakei;
                }

                Note note = notes.get(i);
                long durationMs = Math.round(note.getNoteDuration());
                String currentTimestamp = msToString(note.getTimeStamp());
                
                writer.print(index + "  AX       V     C        00:00:00:00 00:00:00:01 " + currentTimestamp + ":00 " + msToString(note.getTimeStamp() + durationMs) + ":01\n");
                writer.print("* LOC: " + currentTimestamp + ":00 " + note.getColor().toUpperCase() + " " + note.getComment() + "\n \n");
            }
            
        } catch (Exception e) {
            System.out.println("There was an error when creating the marker file: " + e);
        }

        String edl = stringWriter.toString();
        
        return edl;
    }
}

