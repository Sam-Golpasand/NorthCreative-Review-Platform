package com.editingplatform.model;

public record Marker(
    long timestamp, // The format is milliseconds
    long duration, // The format is milliseconds
    String comment,
    String color
) {

}
