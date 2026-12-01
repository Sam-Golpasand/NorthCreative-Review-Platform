package com.editingplatform.service;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class VideoCompressionExceptionTest {

    @Test
    void keepsTheMessage() {
        VideoCompressionException exception = new VideoCompressionException("Not a video file");

        assertEquals("Not a video file", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void keepsTheMessageAndTheCause() {
        IOException cause = new IOException("disk full");

        VideoCompressionException exception = new VideoCompressionException("Could not save compressed video", cause);

        assertEquals("Could not save compressed video", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    void isARuntimeExceptionSoCallersDoNotHaveToCatchIt() {
        assertInstanceOf(RuntimeException.class, new VideoCompressionException("error"));
    }
}
