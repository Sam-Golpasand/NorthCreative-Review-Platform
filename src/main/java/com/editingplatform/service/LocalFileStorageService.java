package com.editingplatform.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class LocalFileStorageService implements FileStorageService {

    private final Path storageLocation;

    public LocalFileStorageService(
            @Value("${video.storage.root}") String location) {

        this.storageLocation = Paths.get(location)
                .toAbsolutePath()
                .normalize();
    }

    @Override
    public String store(MultipartFile file) throws IOException {

        String storageKey = UUID.randomUUID().toString();

        Path destination = storageLocation.resolve(storageKey);

        Files.createDirectories(storageLocation);

        try (InputStream input = file.getInputStream()) {
            Files.copy(input, destination);
        }

        return storageKey;
    }

    @Override
    public Resource load(String filePath) throws IOException {

        Path file = storageLocation.resolve(filePath).normalize();

        if (!file.startsWith(storageLocation) || !Files.exists(file) || file.equals(storageLocation)) {
            throw new FileNotFoundException("Video not found");
        }

        return new FileSystemResource(file);
    }

    @Override
    public void delete(String filePath) throws IOException {

        Path file = storageLocation.resolve(filePath).normalize();

        if (!file.startsWith(storageLocation) || file.equals(storageLocation)) {
            throw new IOException("Invalid storage key");
        }
        Files.deleteIfExists(file);
    }


}
