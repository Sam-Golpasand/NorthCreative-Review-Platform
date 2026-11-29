package com.editingplatform.service;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.editingplatform.dtos.NoteDTO;
import com.editingplatform.model.User;
import com.editingplatform.model.Video;
import com.editingplatform.parser.EdlParser;
import com.editingplatform.parser.ParsedMarker;
import com.editingplatform.parser.XmlParser;
import com.editingplatform.repository.VideoRepository;
import com.editingplatform.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.editingplatform.model.Note;
import com.editingplatform.model.Status;
import com.editingplatform.repository.NoteRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;


@Service 
public class NoteServiceImpl implements NoteService{

    private final NoteRepository noteRepository;
    private final VideoRepository videoRepository;
    private final CurrentUser currentUser;
    private final EdlParser edlParser;
    private final XmlParser xmlParser;

    public NoteServiceImpl(NoteRepository noteRepository, VideoRepository videoRepository, CurrentUser currentUser, EdlParser edlParser, XmlParser xmlParser) {
        this.noteRepository = noteRepository;
        this.videoRepository = videoRepository;
        this.currentUser = currentUser;
        this.edlParser = edlParser;
        this.xmlParser = xmlParser;
    }

    @Override
    @Transactional
    public int importNotes(UUID projectId, int versionId, MultipartFile file) {

        // check the file
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File has no name");
        }
        boolean isEdl = filename.toLowerCase().endsWith(".edl");
        boolean isXml = filename.toLowerCase().endsWith(".xml") || filename.toLowerCase().endsWith(".fcpxml");
        if (!isEdl && !isXml) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File must be an .edl, .xml or .fcpxml file");
        }

        //read the file into a String
        String text;
        try {
            text = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read file");
        }

        // Parse it into markers
        List<ParsedMarker> markers;
        try {
            if (isEdl) {
                markers = edlParser.parse(text);
            } else {
                markers = xmlParser.parse(text);
            }
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        //find the video and the user
        Video video = videoRepository.findByProject_IdAndVersionNo(projectId, versionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Video not found"));
        User author = currentUser.user();

        // turn each marker into a Note
        List<Note> notes = new ArrayList<>();
        for (ParsedMarker marker : markers) {
            Note note = new Note();
            note.setVideo(video);
            note.setUser(author);
            note.setTimeStamp(marker.timeStampMs());
            note.setNoteDuration(marker.durationMs());
            note.setColor(marker.color());
            note.setComment(marker.comment());
            note.setStatus(Status.ACTIVE);
            note.setPublished(true);
            notes.add(note);
        }

        // save all of them
        noteRepository.saveAll(notes);

        return notes.size();
    }

    @Override
    public List<NoteDTO> getPublishedNotes(UUID projectId, int versionId) {
        return noteRepository.findByVideoAndPublished(projectId, versionId, true)
                .stream().map(this::toDTO).toList();
    }

    @Override
    public List<NoteDTO> getUnpublishedNotes(UUID projectId, int versionId) {
        return noteRepository.findDrafts(projectId, versionId, currentUser.user().getId())
                .stream().map(this::toDTO).toList();
    }

    private NoteDTO toDTO(Note note) {
        return new NoteDTO(note.getId(), note.getTimeStamp(), note.getNoteDuration(),
                note.getColor(), note.getComment(), note.isPublished());
    }

    @Override
    @Transactional
    public int submitNotes(UUID projectId, int versionId) {
        List<Note> drafts = noteRepository.findDrafts(projectId, versionId, currentUser.user().getId());
        drafts.forEach(n -> n.setPublished(true));
        return drafts.size(); // transactional saves the changes automatically
    }


    @Override
    public byte[] downloadNotes(UUID projectId, int versionId) {
        List<Note> notes = noteRepository.findExportableNotes(
        projectId,
        versionId,
        Status.ACTIVE
    );

        // We can make a switch statement for the next user stories. 
        // String edl = toEdl(notes);
        String xml = toXml(notes);

        byte[] blob = xml.getBytes(StandardCharsets.UTF_8);
        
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

