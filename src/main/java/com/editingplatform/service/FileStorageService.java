package com.editingplatform.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileStorageService {

    String store(MultipartFile file) throws IOException;

    // We just get the URL to the location of the video instead of the bytes
    String getPlaybackUrl(String stroageKey);

    void delete(String storageKey) throws IOException;
}
