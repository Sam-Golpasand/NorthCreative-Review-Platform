package com.editingplatform.service;

// Thrown when a file is not a usable video or ffmpeg/ffprobe fails
public class VideoCompressionException extends RuntimeException {
    public VideoCompressionException(String message) {
        super(message);
    }

    public VideoCompressionException(String message, Throwable cause) {
        super(message, cause);
    }
}