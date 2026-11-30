package com.editingplatform.service;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// Runs the real ffmpeg on small generated videos.
// The tests are skipped automatically if ffmpeg/ffprobe are not installed on the computer.
class VideoCompressionServiceFfmpegTest {

    private static final int MAX_HEIGHT = 720;

    @TempDir
    Path dir;

    private final VideoCompressionService service =
            new VideoCompressionService("ffmpeg", "ffprobe", 23, MAX_HEIGHT, 5);

    @BeforeAll
    static void requireFfmpeg() {
        assumeTrue(isInstalled("ffmpeg") && isInstalled("ffprobe"),
                "ffmpeg/ffprobe not installed, skipping");
    }


    @Test
    void bigVideoInAnotherFormatIsConvertedToH264WithinMaxHeight() throws Exception {
        // 1080p MPEG-4 video, a format the code must convert
        Path input = makeVideo("big.mp4", "1920x1080", "mpeg4", "8M");
        Path output = dir.resolve("out.mp4");

        service.compress(input, output);

        String info = probe(output);
        assertTrue(info.contains("codec_name=h264"), info);
        assertTrue(info.contains("height=" + MAX_HEIGHT), info);
        assertTrue(info.contains("pix_fmt=yuv420p"), info);
    }

    @Test
    void smallH264VideoIsKeptAtItsOwnSize() throws Exception {
        Path input = makeVideo("small.mp4", "640x360", "libx264", "1M");
        Path output = dir.resolve("out.mp4");

        service.compress(input, output);

        String info = probe(output);
        assertTrue(info.contains("codec_name=h264"), info);
        assertTrue(info.contains("height=360"), info); // never enlarged
    }

    @Test
    void lengthOfTheVideoDoesNotChange() throws Exception {
        // Important for our notes: timestamps must point to the same moment after compression
        Path input = makeVideo("big.mp4", "1920x1080", "mpeg4", "8M");
        Path output = dir.resolve("out.mp4");

        service.compress(input, output);

        assertEquals(duration(input), duration(output), 0.1);
    }

    @Test
    void noTemporaryFileIsLeftBehind() throws Exception {
        Path input = makeVideo("big.mp4", "1920x1080", "mpeg4", "8M");
        Path output = dir.resolve("out.mp4");

        service.compress(input, output);

        assertFalse(Files.exists(dir.resolve("out.mp4.part")));
    }

    @Test
    void fileThatIsNotAVideoIsRejected() throws Exception {
        Path fake = dir.resolve("fake.mp4");
        Files.writeString(fake, "this is just text");
        Path output = dir.resolve("out.mp4");

        assertThrows(VideoCompressionException.class, () -> service.compress(fake, output));
        assertFalse(Files.exists(output));
    }

    @Test
    void clearErrorWhenFfmpegIsMissing() throws Exception {
        VideoCompressionService withoutFfmpeg =
                new VideoCompressionService("no-such-ffmpeg", "no-such-ffprobe", 23, MAX_HEIGHT, 5);
        Path input = makeVideo("small.mp4", "640x360", "libx264", "1M");

        VideoCompressionException exception = assertThrows(VideoCompressionException.class,
                () -> withoutFfmpeg.compress(input, dir.resolve("out.mp4")));

        assertTrue(exception.getMessage().contains("Is ffmpeg installed?"), exception.getMessage());
    }


    @Test
    void uploadedFileIsCompressedIntoAPlayableMp4() throws Exception {
        Path input = makeVideo("upload.mp4", "1920x1080", "mpeg4", "8M");
        MockMultipartFile upload = new MockMultipartFile("file", "upload.mp4", "video/mp4", Files.readAllBytes(input));

        try (CompressedVideo compressed = service.compress(upload)) {
            assertEquals("video/mp4", compressed.getContentType());
            assertTrue(compressed.getSize() > 0);

            Path copy = dir.resolve("result.mp4");
            compressed.transferTo(copy);
            String info = probe(copy);
            assertTrue(info.contains("codec_name=h264"), info);
            assertTrue(info.contains("height=" + MAX_HEIGHT), info);
        }
    }

    @Test
    void uploadThatIsNotAVideoGivesAClearError() {
        MockMultipartFile upload = new MockMultipartFile("file", "fake.mp4", "video/mp4", "not a video".getBytes());

        VideoCompressionException exception = assertThrows(VideoCompressionException.class,
                () -> service.compress(upload));

        assertEquals("Could not compress uploaded video", exception.getMessage());
        assertInstanceOf(VideoCompressionException.class, exception.getCause());
    }


    // Makes a 2-second test video with ffmpeg's built-in test pattern
    private Path makeVideo(String name, String size, String codec, String bitrate) throws Exception {
        Path file = dir.resolve(name);
        runAndGetOutput("ffmpeg", "-loglevel", "error", "-y",
                "-f", "lavfi", "-i", "testsrc2=size=" + size + ":rate=25:duration=2",
                "-c:v", codec, "-b:v", bitrate, "-pix_fmt", "yuv420p", file.toString());
        return file;
    }

    // Returns e.g. "codec_name=h264 height=720 pix_fmt=yuv420p"
    private String probe(Path file) throws Exception {
        return runAndGetOutput("ffprobe", "-v", "error", "-select_streams", "v:0",
                "-show_entries", "stream=codec_name,height,pix_fmt",
                "-of", "default=nw=1", file.toString()).replaceAll("\\R", " ");
    }

    private double duration(Path file) throws Exception {
        return Double.parseDouble(runAndGetOutput("ffprobe", "-v", "error",
                "-show_entries", "format=duration", "-of", "default=nw=1:nk=1", file.toString()).strip());
    }

    private static String runAndGetOutput(String... command) throws Exception {
        Process process = new ProcessBuilder(new ArrayList<>(List.of(command))).redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes());
        assertEquals(0, process.waitFor(), "Command failed: " + String.join(" ", command) + "\n" + output);
        return output;
    }

    private static boolean isInstalled(String program) {
        try {
            return new ProcessBuilder(program, "-version").start().waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
