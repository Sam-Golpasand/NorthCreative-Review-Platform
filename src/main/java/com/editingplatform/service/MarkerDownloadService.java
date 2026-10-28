package com.editingplatform.service;

import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;
import java.util.Scanner;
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

        List<Marker> markers = List.of(
            new Marker(12120, 2131, "lol", "red"),
            new Marker(15121, 2132, "lol marker 2", "blue"),
            new Marker(18122, 2133, "yet another marker", "green"),
            new Marker(25324, 23421, "alright last one", "purple")
        );


        try (PrintWriter writer = new PrintWriter(new FileWriter("./lol.edl"))) {
            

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
                
                writer.print(index + "  AX       V     C        00:00:00:00 00:00:00:01 " + mmToString(markers.get(i).timestamp()) + ":00 " + mmToString(markers.get(i).timestamp() + markers.get(i).duration()) + ":01\n");
                writer.print("* LOC: " + mmToString(markers.get(i).timestamp()) + ":00 " + markers.get(i).color().toUpperCase() + " " + markers.get(i).comment() + "\n \n");
            }
            
            System.out.println("Finished printing");
        } catch (FileNotFoundException e) {
            System.out.println("Cant find the file to print to: " + e);
        } catch (Exception e) {
            System.out.println("There was an error when creating the marker file: " + e);
        }

        return null;
    }
    
    private String mmToString(long mm) {
    
        long seconds = mm / 1000; 
        int minutes = (int)seconds / 60;
        int hours = (minutes / 60) + 1;
        int remainingMinutes = minutes % 60;
        int remainingSeconds = (int)seconds % 60; 
    
        return String.format("%02d:%02d:%02d", hours, remainingMinutes, remainingSeconds);
    }
}

