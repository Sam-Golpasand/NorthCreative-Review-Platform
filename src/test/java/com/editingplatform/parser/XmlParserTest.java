package com.editingplatform.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class XmlParserTest {

    private final XmlParser parser = new XmlParser();

    private static final String FCPXML = """
            <?xml version="1.0" encoding="UTF-8"?>
            <!DOCTYPE fcpxml>
            <fcpxml version="1.11">
                <resources>
                    <format id="r1" name="FFVideoFormat1080p24" frameDuration="100/2400s" width="1920" height="1080"/>
                </resources>
                <library>
                    <event name="Imported Markers Event">
                        <project name="Marker Sequence">
                            <sequence format="r1">
                                <spine>
                                    <gap name="Marker Track" offset="0s" duration="86400s" start="0s">
                                        <marker start="12120/1000s" duration="2131/1000s" value="lol" note="red"/>
                                        <marker start="15121/1000s" duration="2132/1000s" value="lol marker 2" note="blue"/>
                                        <marker start="18122/1000s" duration="2133/1000s" value="yet another marker" note="green"/>
                                        <marker start="25324/1000s" duration="23421/1000s" value="alright last one" note="purple"/>
                                    </gap>
                                </spine>
                            </sequence>
                        </project>
                    </event>
                </library>
            </fcpxml>
            """;

    @Test
    void parsesAllMarkersFromFcpxml() {
        List<ParsedMarker> markers = parser.parse(FCPXML);
        assertEquals(4, markers.size());
    }

    @Test
    void convertsStartToMs() {
        List<ParsedMarker> markers = parser.parse(FCPXML);

        assertEquals(12_120, markers.get(0).timeStampMs());
        assertEquals(15_121, markers.get(1).timeStampMs());
        assertEquals(18_122, markers.get(2).timeStampMs());
        assertEquals(25_324, markers.get(3).timeStampMs());
    }

    @Test
    void convertsDurationToMs() {
        List<ParsedMarker> markers = parser.parse(FCPXML);

        assertEquals(2_131f, markers.get(0).durationMs(), 0.01f);
        assertEquals(23_421f, markers.get(3).durationMs(), 0.01f);
    }

    @Test
    void readsColorAndCommentFromMarker() {
        ParsedMarker first = parser.parse(FCPXML).getFirst();

        assertEquals("red", first.color());
        assertEquals("lol", first.comment());
    }

    @Test
    void lowercasesColor() {
        String xml = """
                <fcpxml><marker start="1s" duration="1s" value="hi" note="BLUE"/></fcpxml>
                """;

        assertEquals("blue", parser.parse(xml).getFirst().color());
    }

    @Test
    void parsesWholeSecondTimes() {
        String xml = """
                <fcpxml><marker start="5s" duration="2s" value="hi" note="red"/></fcpxml>
                """;

        ParsedMarker marker = parser.parse(xml).getFirst();

        assertEquals(5_000, marker.timeStampMs());
        assertEquals(2_000f, marker.durationMs(), 0.01f);
    }

    @Test
    void ignoresNonMarkerElements() {
        String xml = """
                <fcpxml>
                    <gap name="Marker Track" offset="0s" duration="86400s" start="0s">
                        <title name="not a marker"/>
                        <marker start="1s" duration="1s" value="hi" note="red"/>
                    </gap>
                </fcpxml>
                """;

        assertEquals(1, parser.parse(xml).size());
    }

    @Test
    void throwsOnEmptyInput() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(""));
    }

    @Test
    void throwsWhenNoMarkers() {
        String xml = """
                <fcpxml version="1.11">
                    <library></library>
                </fcpxml>
                """;

        assertThrows(IllegalArgumentException.class, () -> parser.parse(xml));
    }

    @Test
    void throwsOnMalformedXml() {
        String xml = "<fcpxml><marker start=\"1s\"";

        assertThrows(IllegalArgumentException.class, () -> parser.parse(xml));
    }

    @Test
    void throwsOnMalformedTime() {
        String xml = """
                <fcpxml><marker start="not-a-time" duration="1s" value="hi" note="red"/></fcpxml>
                """;

        assertThrows(IllegalArgumentException.class, () -> parser.parse(xml));
    }
}
