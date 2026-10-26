package com.editingplatform.service;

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
        List<Marker> markers = markerRepository.findMarkersByProjectAndVersion(projectId, versionID);

        // TODO: Return the generated .eld file
        return null;
    }
    
}
