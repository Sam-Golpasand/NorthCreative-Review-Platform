package com.editingplatform.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalFileStorageServiceTest {

    @TempDir
    Path tempDir;

    private Path storagePath;
    private LocalFileStorageService storageService;

    @BeforeEach
    void setUp() {
        storagePath = tempDir.resolve("storage");
        storageService = new LocalFileStorageService(
                storagePath.toString());
    }

    @Test
    void storeSavesFileWithCorrectContent() throws IOException {
        byte[] content = {1, 2, 3, 4};

        MockMultipartFile file = new MockMultipartFile(
                "file", "video.mp4", "video/mp4", content);

        String key = storageService.store(file);

        assertNotNull(key);
        assertTrue(Files.exists(storagePath.resolve(key)));
        assertArrayEquals(content,
                Files.readAllBytes(storagePath.resolve(key)));
    }

    @Test
    void storeGeneratesUniqueStorageKeys() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "video.mp4", "video/mp4",
                new byte[]{1, 2, 3});

        String firstKey = storageService.store(file);
        String secondKey = storageService.store(file);

        assertNotEquals(firstKey, secondKey);
        assertTrue(Files.exists(storagePath.resolve(firstKey)));
        assertTrue(Files.exists(storagePath.resolve(secondKey)));
    }

    @Test
    void loadReturnsExistingFile() throws IOException {
        Files.createDirectories(storagePath);

        byte[] content = {1, 2, 3};
        Files.write(storagePath.resolve("video"), content);

        Resource resource = storageService.load("video");

        assertTrue(resource.exists());

        try (InputStream input = resource.getInputStream()) {
            assertArrayEquals(content, input.readAllBytes());
        }
    }

    @Test
    void loadThrowsExceptionWhenFileDoesNotExist() {
        assertThrows(FileNotFoundException.class,
                () -> storageService.load("missing-video"));
    }

    @Test
    void loadRejectsPathOutsideStorage() throws IOException {
        Files.createDirectories(storagePath);
        Files.write(tempDir.resolve("outside.txt"),
                new byte[]{1, 2, 3});

        assertThrows(FileNotFoundException.class,
                () -> storageService.load("../outside.txt"));
    }

    @Test
    void loadRejectsStorageRoot() throws IOException {
        Files.createDirectories(storagePath);

        assertThrows(FileNotFoundException.class,
                () -> storageService.load("."));
    }

    @Test
    void deleteRemovesExistingFile() throws IOException {
        Files.createDirectories(storagePath);

        Path file = storagePath.resolve("video");
        Files.write(file, new byte[]{1, 2, 3});

        storageService.delete("video");

        assertFalse(Files.exists(file));
    }

    @Test
    void deleteDoesNotThrowWhenFileDoesNotExist()
            throws IOException {

        Files.createDirectories(storagePath);

        assertDoesNotThrow(
                () -> storageService.delete("missing-video"));
    }

    @Test
    void deleteRejectsPathOutsideStorage() throws IOException {
        Files.createDirectories(storagePath);

        Path outsideFile = tempDir.resolve("outside.txt");
        Files.write(outsideFile, new byte[]{1, 2, 3});

        assertThrows(IOException.class,
                () -> storageService.delete("../outside.txt"));

        assertTrue(Files.exists(outsideFile));
    }

    @Test
    void deleteRejectsStorageRoot() throws IOException {
        Files.createDirectories(storagePath);

        assertThrows(IOException.class,
                () -> storageService.delete("."));

        assertTrue(Files.isDirectory(storagePath));
    }
}
