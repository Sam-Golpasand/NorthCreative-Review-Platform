package com.editingplatform.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CompressedVideoTest {

    @TempDir
    Path tempDir;

    private Path workDirectory;
    private Path videoFile;
    private final byte[] content = {1, 2, 3, 4, 5};

    @BeforeEach
    void setUp() throws Exception {
        // Same layout as VideoCompressionService: a work folder with compressed.mp4 inside
        workDirectory = Files.createDirectory(tempDir.resolve("video-compression-test"));
        videoFile = workDirectory.resolve("compressed.mp4");
        Files.write(videoFile, content);
    }

    @Test
    void describesItselfAsAnMp4Upload() {
        CompressedVideo video = new CompressedVideo(videoFile, workDirectory);

        assertEquals("file", video.getName());
        assertEquals("video.mp4", video.getOriginalFilename());
        assertEquals("video/mp4", video.getContentType());
    }

    @Test
    void sizeAndBytesComeFromTheFileOnDisk() throws Exception {
        CompressedVideo video = new CompressedVideo(videoFile, workDirectory);

        assertEquals(5, video.getSize());
        assertFalse(video.isEmpty());
        assertArrayEquals(content, video.getBytes());
    }

    @Test
    void emptyFileIsEmpty() throws Exception {
        Files.write(videoFile, new byte[0]);
        CompressedVideo video = new CompressedVideo(videoFile, workDirectory);

        assertTrue(video.isEmpty());
    }

    @Test
    void inputStreamReadsTheWholeFile() throws Exception {
        CompressedVideo video = new CompressedVideo(videoFile, workDirectory);

        try (InputStream input = video.getInputStream()) {
            assertArrayEquals(content, input.readAllBytes());
        }
    }

    @Test
    void transferToPathCopiesTheFile() throws Exception {
        CompressedVideo video = new CompressedVideo(videoFile, workDirectory);
        Path destination = tempDir.resolve("copy-path.mp4");

        video.transferTo(destination);

        assertArrayEquals(content, Files.readAllBytes(destination));
    }

    @Test
    void transferToFileCopiesTheFile() throws Exception {
        CompressedVideo video = new CompressedVideo(videoFile, workDirectory);
        File destination = tempDir.resolve("copy-file.mp4").toFile();

        video.transferTo(destination);

        assertArrayEquals(content, Files.readAllBytes(destination.toPath()));
    }

    @Test
    void closeDeletesTheWholeWorkFolder() throws Exception {
        Files.write(workDirectory.resolve("original.mp4"), content); // the original upload is also in the folder

        try (CompressedVideo video = new CompressedVideo(videoFile, workDirectory)) {
            assertTrue(Files.exists(videoFile));
        }

        assertFalse(Files.exists(workDirectory));
    }

    @Test
    void sizeThrowsWhenTheFileIsGone() throws Exception {
        CompressedVideo video = new CompressedVideo(videoFile, workDirectory);
        Files.delete(videoFile);

        assertThrows(IllegalStateException.class, video::getSize);
    }

    @Test
    void closeThrowsWhenTheWorkFolderIsAlreadyGone() throws Exception {
        CompressedVideo video = new CompressedVideo(videoFile, workDirectory);
        video.close();

        // Closing a second time: the folder no longer exists
        assertThrows(IllegalStateException.class, video::close);
    }
}
