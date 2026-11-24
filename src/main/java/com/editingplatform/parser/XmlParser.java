package com.editingplatform.parser;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

@Component
public class XmlParser {

    /**
     * Parses the supplied XML content and extracts all marker elements into parsed marker objects.
     * Marker start and duration attributes are converted to milliseconds, the value attribute is used
     * as the marker comment, and the note attribute is used as the marker color.
     *
     * @param xml the XML content to parse
     * @return a list of parsed markers extracted from the XML content
     * @throws IllegalArgumentException if the XML content is null, blank, malformed, contains no markers,
     *                                  or contains malformed marker time values
     */
    public List<ParsedMarker> parse(String xml) {
        if (xml == null || xml.isBlank()) {
            throw new IllegalArgumentException("XML file is empty");
        }

        Document document;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // Dont load external files/entities (security)
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

            DocumentBuilder builder = factory.newDocumentBuilder();
            document = builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalArgumentException("Malformed XML file");
        }

        List<ParsedMarker> markers = new ArrayList<>();

        NodeList markerNodes = document.getElementsByTagName("marker");
        for (int i = 0; i < markerNodes.getLength(); i++) {
            Element marker = (Element) markerNodes.item(i);

            long timeStampMs = timeToMs(marker.getAttribute("start"));
            long durationMs = timeToMs(marker.getAttribute("duration"));
            String comment = marker.getAttribute("value");
            String color = marker.getAttribute("note").toLowerCase();

            markers.add(new ParsedMarker(timeStampMs, durationMs, color, comment));
        }

        if (markers.isEmpty()) {
            throw new IllegalArgumentException("No markers found in XML file");
        }

        return markers;
    }

    // converts into milliseconds
    private long timeToMs(String time) {
        if (time == null || time.isBlank()) {
            return 0;
        }
        if (!time.endsWith("s")) {
            throw new IllegalArgumentException("Malformed time: " + time);
        }

        String value = time.substring(0, time.length() - 1); // remove the "s"

        try {
            if (value.contains("/")) {
                String[] parts = value.split("/");
                double numerator = Double.parseDouble(parts[0]);
                double denominator = Double.parseDouble(parts[1]);
                return Math.round(numerator / denominator * 1000);
            } else {
                return Math.round(Double.parseDouble(value) * 1000);
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Malformed time: " + time);
        }
    }
}