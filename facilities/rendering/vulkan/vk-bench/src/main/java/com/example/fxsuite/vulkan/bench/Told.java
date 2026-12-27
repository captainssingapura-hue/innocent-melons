package com.example.fxsuite.vulkan.bench;

import melons.innocent.core.gauges.Measures;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * What a walk tells its console of itself, every so many pictures.
 *
 * @param millis   how long a picture has taken since it was last told, in thousandths of a second
 * @param memory   what is held on the card
 * @param lamps    what is said of the lights
 * @param measures how long each task's parts took
 * @param place    what the place says of itself: nothing, or some lines
 */
public record Told(double millis, String memory, String lamps, Measures measures, String place) {

    /** How long a picture takes, and how many there are a second. */
    public String frame() {
        return String.format(Locale.ENGLISH, "A frame: %.1f ms (%.0f a second)", millis, 1000 / millis);
    }

    /** All of it but how long a picture takes, line by line. */
    public List<String> more() {
        return Stream.of(List.of(memory, lamps), measures.said(), List.of(place)).flatMap(List::stream).toList();
    }
}
