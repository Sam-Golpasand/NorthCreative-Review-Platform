package com.editingplatform.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class EdlParserTest {

    private final EdlParser parser = new EdlParser();

    private static final String RESOLVE_EDL = """
            TITLE: Timeline 1
            FCM: NON-DROP FRAME

            001  001      V     C        01:00:12:00 01:00:12:01 01:00:12:00 01:00:12:01
            * LOC: 01:00:12:00 RED lol |C:ResolveColorBlue |M:Blue Marker |D:1

            002  001      V     C        01:00:15:00 01:00:15:01 01:00:15:00 01:00:15:01
            * LOC: 01:00:15:00 BLUE lol marker 2 |C:ResolveColorBlue |M:Blue Marker |D:1

            003  001      V     C        01:00:18:00 01:00:18:01 01:00:18:00 01:00:18:01
            * LOC: 01:00:18:00 GREEN yet another marker |C:ResolveColorBlue |M:Blue Marker |D:1

            004  001      V     C        01:00:25:00 01:00:25:01 01:00:25:00 01:00:25:01
            * LOC: 01:00:25:00 PURPLE alright last one |C:ResolveColorBlue |M:Blue Marker |D:1
            """;

    @Test
    void parsesAllMarkersFromResolveEdl() {
        List<ParsedMarker> markers = parser.parse(RESOLVE_EDL);
        assertEquals(4, markers.size());
    }

    @Test
    void convertsTimecodeToMsAndRemovesOneHourOffset() {
        List<ParsedMarker> markers = parser.parse(RESOLVE_EDL);

        assertEquals(12_000, markers.get(0).timeStampMs());
        assertEquals(15_000, markers.get(1).timeStampMs());
        assertEquals(18_000, markers.get(2).timeStampMs());
        assertEquals(25_000, markers.get(3).timeStampMs());
    }

    @Test
    void readsColorAndCommentFromResolveLine() {
        ParsedMarker first = parser.parse(RESOLVE_EDL).getFirst();

        assertEquals("blue", first.color());
        assertEquals("RED lol", first.comment());
    }

    @Test
    void parsesOwnExportFormatWithoutResolveFields() {
        String edl = """
                TITLE: Doesn't matter i think
                FCM: NON-DROP FRAME

                001  AX       V     C        00:00:00:00 00:00:00:01 01:00:12:00 01:00:12:01
                * LOC: 01:00:12:00 RED fix the color grade here
                """;

        List<ParsedMarker> markers = parser.parse(edl);

        assertEquals(1, markers.size());
        assertEquals(12_000, markers.getFirst().timeStampMs());
        assertEquals("red", markers.getFirst().color());
        assertEquals("fix the color grade here", markers.getFirst().comment());
        assertEquals(0f, markers.getFirst().durationMs(), 0.01f);
    }

    @Test
    void ignoresNonLocLines() {
        String edl = """
                TITLE: Timeline 1
                FCM: NON-DROP FRAME
                001  001      V     C        01:00:12:00 01:00:12:01 01:00:12:00 01:00:12:01
                * FROM CLIP NAME: something.mov
                * LOC: 01:00:12:00 RED lol |C:ResolveColorBlue |M:Blue Marker |D:1
                """;

        assertEquals(1, parser.parse(edl).size());
    }

    @Test
    void throwsOnEmptyInput() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(""));
    }

    @Test
    void throwsWhenNoMarkers() {
        String edl = """
                TITLE: Timeline 1
                FCM: NON-DROP FRAME
                """;

        assertThrows(IllegalArgumentException.class, () -> parser.parse(edl));
    }

    @Test
    void throwsOnMalformedLocLine() {
        String edl = "* LOC: not-a-timecode RED broken";

        assertThrows(IllegalArgumentException.class, () -> parser.parse(edl));
    }
}