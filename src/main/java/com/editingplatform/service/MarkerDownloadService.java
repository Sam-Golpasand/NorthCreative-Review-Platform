package com.editingplatform.service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.editingplatform.model.Marker;
import com.editingplatform.repository.MarkerRepository;

// TO Sam: Implement the connection to the .edl file generator here

@Service 
public class MarkerDownloadService {

    private final MarkerRepository markerRepository;

    public MarkerDownloadService(MarkerRepository markerRepository) {
        this.markerRepository = markerRepository;
    }

    public byte[] downloadMarkers(UUID projectId, UUID versionID) {
        // List<Marker> markers = markerRepository.findMarkersByProjectAndVersion(projectId, versionID);

        // TODO remove this once markers are in database
        List<Marker> markers = List.of(
            new Marker(12120, 2131, "lol", "red"),
            new Marker(15121, 2132, "lol marker 2", "blue"),
            new Marker(18122, 2133, "yet another marker", "green"),
            new Marker(25324, 23421, "alright last one", "purple")
        );

        // We can make a switch statement for the next user stories. 
        // String edl = toEdl(markers);
        String edl = toXml(markers);

        byte[] blob = edl.getBytes(StandardCharsets.UTF_8);
        
        return blob;
    }
    
    private String mmToString(long mm) {
    
        long seconds = mm / 1000; 
        int minutes = (int)seconds / 60;
        int hours = (minutes / 60) + 1;
        int remainingMinutes = minutes % 60;
        int remainingSeconds = (int)seconds % 60; 
    
        return String.format("%02d:%02d:%02d", hours, remainingMinutes, remainingSeconds);
    }


    private String toXml(List<Marker> markers) {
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
    
                for (Marker marker : markers) {
                    // Convert milliseconds to FCPX rational time format
                    String start = marker.timestamp() + "/1000s";
                    
                    String duration = marker.duration() + "/1000s";
                    
                    
                    writer.print(String.format(
                        "                                            <marker start=\"%s\" duration=\"%s\" value=\"%s\" note=\"%s\"/>\n", 
                        start, duration, marker.comment(), marker.color()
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


    private String toEdl(List<Marker> markers) {

        StringWriter stringWriter = new StringWriter();

        try (PrintWriter writer = new PrintWriter(stringWriter)) {
            

            writer.print("""
                TITLE: Doesn't matter i think
                FCM: NON-DROP FRAME
                
                """);

            for (int i = 0; i < markers.size(); i++) {

                String index = "";
                int fakei = i + 1;
                
                if (fakei < 10) {
                   index = "00" + fakei; 
                } else if (fakei < 100) {
                    index = "0" + fakei;
                } else {
                    index = "" + fakei;
                }

                String currentTimestamp = mmToString(markers.get(i).timestamp());
                
                writer.print(index + "  AX       V     C        00:00:00:00 00:00:00:01 " + currentTimestamp + ":00 " + mmToString(markers.get(i).timestamp() + markers.get(i).duration()) + ":01\n");
                writer.print("* LOC: " + currentTimestamp + ":00 " + markers.get(i).color().toUpperCase() + " " + markers.get(i).comment() + "\n \n");
            }
            
        } catch (Exception e) {
            System.out.println("There was an error when creating the marker file: " + e);
        }

        String edl = stringWriter.toString();
        
        return edl;
    }
}

