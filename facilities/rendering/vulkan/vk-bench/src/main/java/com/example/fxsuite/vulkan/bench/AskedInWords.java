package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.worked.Daylight;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;

/**
 * What a walk is asked of its light and its picture, in the words a program is told it by: read as it begins, and
 * written for another program to begin as this one stands.
 *
 * @param asked what is asked
 */
public record AskedInWords(Asked asked) {

    /** How much glow is laid round what is bright, unless a run says: a share. */
    private static final double GLOW = 0.02;

    /** Asked what this program was told, where it was told; {@code lights} the way lights light where it was not. */
    void told(final String lights) {
        final Light noon = new Daylight().light();
        asked.shadowed(is("bench.shadows", true));
        asked.sun(number("bench.sun.high", noon.sunHigh()), number("bench.sun.round", noon.sunRound()));
        asked.night(is("bench.night", false));
        asked.steadied(is("bench.steady", true));
        asked.clocked(is("bench.sky", false));
        asked.quickened(number("bench.sky.speed", asked.quickened()));
        asked.shadowing(System.getProperty("bench.shadows.mode", ""));
        asked.mirrored(is("bench.mirrors", true));
        asked.spread(is("bench.bright.skin", true));
        asked.lighting(System.getProperty("bench.lights", lights));
        asked.brightness(new Asked.Brightness(true, is("bench.bright", true), number("bench.bright.stops", 0), number(
                "bench.bright.glow", GLOW), is("bench.bright.follows", true)));
        asked.almanac(asked.almanac().told(System.getProperty("bench.sky.at", ""), System.getProperty(
                "bench.sky.when", ""), System.getProperty("bench.sky.zone", "")));
    }

    /** What is asked now, each by its name. */
    public Map<String, String> options() {
        final Map<String, String> options = new TreeMap<>();
        final Asked.Brightness bright = asked.brightness();
        final Asked.Almanac almanac = asked.almanac();
        options.put("bench.shadows", String.valueOf(asked.shadowed()));
        options.put("bench.sun.high", String.valueOf(asked.sun().high()));
        options.put("bench.sun.round", String.valueOf(asked.sun().round()));
        options.put("bench.night", String.valueOf(asked.night()));
        options.put("bench.steady", String.valueOf(asked.steady()));
        options.put("bench.sky", String.valueOf(asked.clocked()));
        options.put("bench.sky.speed", String.valueOf(asked.quickened()));
        options.put("bench.shadows.mode", asked.shadowing().name());
        options.put("bench.mirrors", String.valueOf(asked.mirrored()));
        options.put("bench.bright.skin", String.valueOf(asked.spread()));
        options.put("bench.lights", asked.lighting().name());
        options.put("bench.bright", String.valueOf(bright.truly()));
        options.put("bench.bright.stops", String.valueOf(bright.stops()));
        options.put("bench.bright.glow", String.valueOf(bright.glow()));
        options.put("bench.bright.follows", String.valueOf(bright.follows()));
        options.put("bench.sky.at", almanac.latitude() + "," + almanac.longitude());
        options.put("bench.sky.when", LocalDateTime.ofInstant(almanac.begins(), almanac.zone()).toString());
        options.put("bench.sky.zone", almanac.zone().getId());
        return options;
    }

    private boolean is(final String name, final boolean otherwise) {
        return Boolean.parseBoolean(System.getProperty(name, String.valueOf(otherwise)));
    }

    private double number(final String name, final double otherwise) {
        return Double.parseDouble(System.getProperty(name, String.valueOf(otherwise)));
    }
}
