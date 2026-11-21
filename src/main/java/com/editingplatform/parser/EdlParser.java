package com.editingplatform.parser;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class EdlParser {

    /**
     * Parses EDL content and extracts marker entries from lines beginning with the marker location prefix.
     * Marker timestamps are converted from timecode to milliseconds, colors are read from Resolve color
     * metadata when present or inferred from the marker text, and remaining text is used as the comment.
     *
     * @param edl the EDL file content to parse
     * @return a list of parsed markers extracted from the EDL content
     * @throws IllegalArgumentException if the EDL content is null, blank, contains malformed marker data,
     *                                  contains malformed timecode data, or contains no markers
     */
    public List<ParsedMarker> parse(String edl) {
        if (edl == null || edl.isBlank()) {
            throw new IllegalArgumentException("EDL file is empty");
        }

        List<ParsedMarker> markers = new ArrayList<>();

        String[] lines = edl.split("\n");

        for (String line : lines) {
            line = line.trim();

            if (!line.startsWith("* LOC:")) {
                continue;
            }

            String withoutPrefix = line.substring("* LOC:".length()).trim();

            // The timecode
            if (withoutPrefix.length() < 11) {
                throw new IllegalArgumentException("Malformed marker line: " + line);
            }
            String timecode = withoutPrefix.substring(0, 11);
            String rest = withoutPrefix.substring(11).trim();

            long timeStampMs = timecodeToMs(timecode);

            String[] parts = rest.split("\\|");
            String text = parts[0].trim();

            String color = null;
            for (String part : parts) {
                part = part.trim();
                if (part.startsWith("C:ResolveColor")) {
                    color = part.substring("C:ResolveColor".length()).toLowerCase();
                }
            }

            String comment;
            if (color != null) {
                comment = text;
            } else {
                int firstSpace = text.indexOf(" ");
                if (firstSpace == -1) {
                    color = text.toLowerCase();
                    comment = "";
                } else {
                    color = text.substring(0, firstSpace).toLowerCase();
                    comment = text.substring(firstSpace + 1);
                }
            }

            markers.add(new ParsedMarker(timeStampMs, 0f, color, comment));
        }

        if (markers.isEmpty()) {
            throw new IllegalArgumentException("No markers found in EDL file");
        }

        return markers;
    }

    private long timecodeToMs(String timecode) {
        String[] time = timecode.split(":");
        if (time.length != 4) {
            throw new IllegalArgumentException("Malformed timecode: " + timecode);
        }

        int hours = Integer.parseInt(time[0]);
        int minutes = Integer.parseInt(time[1]);
        int seconds = Integer.parseInt(time[2]);

        if (hours >= 1) {
            hours = hours - 1;
        }

        return (hours * 3600L + minutes * 60L + seconds) * 1000;
    }
}