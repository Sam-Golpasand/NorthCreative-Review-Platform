package com.editingplatform.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

// Turns any upload into a browser-playable H.264 MP4. Only re-encodes when needed.
@Service
public class VideoCompressionService {

    private static final Logger log = LoggerFactory.getLogger(VideoCompressionService.class);

    private final String ffmpeg;
    private final String ffprobe;
    private final int crf;
    private final int maxHeight;
    private final int timeoutMinutes;

    public VideoCompressionService(
            @Value("${video.compression.ffmpeg-path}") String ffmpeg,
            @Value("${video.compression.ffprobe-path}") String ffprobe,
            @Value("${video.compression.crf}") int crf,
            @Value("${video.compression.max-height}") int maxHeight,
            @Value("${video.compression.timeout-minutes}") int timeoutMinutes) {
        this.ffmpeg = ffmpeg;
        this.ffprobe = ffprobe;
        this.crf = crf;
        this.maxHeight = maxHeight;
        this.timeoutMinutes = timeoutMinutes;
    }

    // throws VideoCompressionException if the file is not a video or ffmpeg fails
    public void compress(Path input, Path output) {
        // Read the video's codec, colour format, height and bitrate
        Map<String, String> info = new HashMap<>();
        for (String line : run(ffprobe, "-v", "error", "-select_streams", "v:0",
                "-show_entries", "stream=codec_name,pix_fmt,height:format=bit_rate",
                "-of", "default=nw=1", input.toString()).split("\\R")) {
            String[] keyValue = line.split("=", 2);
            if (keyValue.length == 2) info.put(keyValue[0], keyValue[1]);
        }
        if (!info.containsKey("codec_name")) {
            throw new VideoCompressionException("Not a video file");
        }

        // Keep the video as it is if it already fits, otherwise re-encode it to H.264
        boolean copy = canCopyVideo(info.get("codec_name"), info.get("pix_fmt"),
                number(info.get("height")), number(info.get("bit_rate")) / 1000000, maxHeight);
        List<String> video = copy
                ? List.of("-c:v", "copy")
                : List.of("-c:v", "libx264", "-crf", String.valueOf(crf), "-preset", "slow",
                          "-pix_fmt", "yuv420p", "-vf", "scale=-2:'min(" + maxHeight + ",ih)'");

        // Write to a temp file first, so a failed run never leaves a broken video behind
        Path partial = output.resolveSibling(output.getFileName() + ".part");
        List<String> cmd = new ArrayList<>(List.of(ffmpeg, "-nostdin", "-y", "-i", input.toString(),
                "-map", "0:v:0", "-map", "0:a:0?"));   // first video + first audio (if any)
        cmd.addAll(video);
        cmd.addAll(List.of("-c:a", "aac",              // AAC audio plays in every browser
                "-movflags", "+faststart",             // can start playing before fully downloaded
                "-write_tmcd", "0", "-f", "mp4", partial.toString()));
        try {
            run(cmd.toArray(String[]::new));
            Files.move(partial, output, StandardCopyOption.REPLACE_EXISTING);
            log.info("{} {}: {} MB -> {} MB", copy ? "Repackaged" : "Re-encoded", info.get("codec_name"),
                    Files.size(input) / 1048576, Files.size(output) / 1048576);
        } catch (IOException e) {
            throw new VideoCompressionException("Could not save compressed video", e);
        } finally {
            partial.toFile().delete();
        }
    }

    // AI generated
    // Streams an uploaded MultipartFile into a temporary working directory, compresses it,
    // and cleans up temporary files on failure so the caller receives a ready-to-use result.
    public CompressedVideo compress(MultipartFile original) {
        Path directory = null;

        try {
            // Isolated temp folder per upload to avoid filename collisions and keep cleanup simple
            directory = Files.createTempDirectory("video-compression-");

            Path input = directory.resolve("original.mp4");
            Path output = directory.resolve("compressed.mp4");

            // Stream rather than load into memory so large uploads (e.g., multi-GB videos) don't OOM
            try (var inputStream = original.getInputStream()) {
                Files.copy(inputStream, input);
                log.info("Temporary file: {}", input);
            }

            log.info("Original upload size: {} bytes", original.getSize());
            log.info("Temporary file size: {} bytes", Files.size(input));

            // Delegate probe + ffmpeg encoding/remuxing to the Path-based compress overload
            compress(input, output);

            // Caller is responsible for closing/cleaning up CompressedVideo after storing the result
            return new CompressedVideo(output, directory);

        } catch (IOException | RuntimeException e) {
            // Avoid leaving orphaned temp files on disk if copying or compression fails
            deleteDirectory(directory);
            log.error("Video compression failed", e);
            throw new VideoCompressionException(
                    "Could not compress uploaded video", e);
        }
    }

    // True if the video already plays in every browser and is small enough, so re-encoding would
    // only cost time and quality (and can even make the file bigger).
    static boolean canCopyVideo(String codec, String pixFmt, double height, double mbps, int maxHeight) {
        return "h264".equals(codec)         // browsers can decode it
                && "yuv420p".equals(pixFmt) // 8-bit (10-bit H.264 does not play everywhere)
                && height <= maxHeight      // not larger than we want to store
                && mbps > 0 && mbps <= 5;   // already compressed enough
    }

    private static double number(String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return 0; }
    }

    // Runs a command and returns its output. Throws if it fails or takes too long.
    private String run(String... command) {
        try {
            Path log = Files.createTempFile("ffmpeg-", ".log"); // a file, so ffmpeg never blocks on a full buffer
            try {
                Process p = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile()).start();
                if (!p.waitFor(timeoutMinutes, TimeUnit.MINUTES)) {
                    p.destroyForcibly();
                    throw new VideoCompressionException(command[0] + " timed out");
                }
                String output = Files.readString(log);
                if (p.exitValue() != 0) throw new VideoCompressionException(command[0] + " failed: " + output.strip());
                return output;
            } finally {
                Files.deleteIfExists(log);
            }
        } catch (IOException e) {
            throw new VideoCompressionException("Could not run " + command[0] + ". Is ffmpeg installed?", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new VideoCompressionException("Interrupted", e);
        }
    }

    // AI generated
    // Deletes a temporary directory and everything inside it, logging warnings
    // instead of throwing if individual files or the directory cannot be removed.
    private void deleteDirectory(Path directory) {
        if (directory == null) return;

        try (var paths = Files.walk(directory)) {
            paths.sorted(java.util.Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            log.warn("Could not delete temporary file {}", path, e);
                        }
                    });
        } catch (IOException e) {
            log.warn("Could not delete temporary directory {}", directory, e);
        }
    }
}