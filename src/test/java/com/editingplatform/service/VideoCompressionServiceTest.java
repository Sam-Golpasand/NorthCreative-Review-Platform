package com.editingplatform.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VideoCompressionServiceTest {

    private static final int MAX_HEIGHT = 720;

    @Test
    void smallH264VideoIsKeptAsItIs() {
        assertTrue(VideoCompressionService.canCopyVideo("h264", "yuv420p", 720, 2.0, MAX_HEIGHT));
    }

    @Test
    void h265VideoIsConverted() {
        assertFalse(VideoCompressionService.canCopyVideo("hevc", "yuv420p", 720, 2.0, MAX_HEIGHT));
    }

    @Test
    void tenBitVideoIsConverted() {
        assertFalse(VideoCompressionService.canCopyVideo("h264", "yuv420p10le", 720, 2.0, MAX_HEIGHT));
    }

    @Test
    void videoTallerThanMaxHeightIsConverted() {
        assertFalse(VideoCompressionService.canCopyVideo("h264", "yuv420p", 1080, 2.0, MAX_HEIGHT));
    }

    @Test
    void videoWithHighBitrateIsConverted() {
        assertFalse(VideoCompressionService.canCopyVideo("h264", "yuv420p", 720, 25.0, MAX_HEIGHT));
    }

    @Test
    void videoWithUnknownBitrateIsConverted() {
        assertFalse(VideoCompressionService.canCopyVideo("h264", "yuv420p", 720, 0, MAX_HEIGHT));
    }
}