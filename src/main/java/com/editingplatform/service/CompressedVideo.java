package com.editingplatform.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

// AI generated
// Wraps a compressed video file on disk as a Spring MultipartFile so downstream storage
// code can read/stream it uniformly, while also implementing AutoCloseable to clean up
// its temporary working directory once done.
public class CompressedVideo implements MultipartFile, AutoCloseable {

    // Path to the compressed output file (e.g. compressed.mp4) inside the temp directory
    private final Path file;
    // Temporary directory holding the input, intermediate, and compressed files
    private final Path directory;

    public CompressedVideo(Path file, Path directory) {
        this.file = file;
        this.directory = directory;
    }

    // Form field name expected by MultipartFile consumers
    @Override
    public String getName() {
        return "file";
    }

    // Normalized filename presented to storage/upload callers rather than the temp filename
    @Override
    public String getOriginalFilename() {
        return "video.mp4";
    }

    // Output is always normalized to MP4 by VideoCompressionService
    @Override
    public String getContentType() {
        return "video/mp4";
    }

    @Override
    public boolean isEmpty() {
        return getSize() == 0;
    }

    // Converts checked IOException to IllegalStateException because MultipartFile.getSize()
    // does not declare any checked exceptions
    @Override
    public long getSize() {
        try {
            return Files.size(file);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    // Reads the entire file into memory; prefer getInputStream() or transferTo() for large videos
    @Override
    public byte[] getBytes() throws IOException {
        return Files.readAllBytes(file);
    }

    // Opens a fresh stream directly from disk so large files don't need to fit in RAM
    @Override
    public InputStream getInputStream() throws IOException {
        return Files.newInputStream(file);
    }

    @Override
    public void transferTo(File dest) throws IOException {
        Files.copy(file, dest.toPath());
    }

    @Override
    public void transferTo(Path dest) throws IOException {
        Files.copy(file, dest);
    }

    // Deletes the entire temporary directory and its contents when the try-with-resources block exits.
    // Note: unlike VideoCompressionService.deleteDirectory, this throws on failure instead of
    // catching/logging quietly, and assumes `directory` still exists.
    @Override
    public void close() {
        try (var paths = Files.walk(directory)) {
            paths.sorted(java.util.Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not clean up compressed video", e);
        }
    }
}