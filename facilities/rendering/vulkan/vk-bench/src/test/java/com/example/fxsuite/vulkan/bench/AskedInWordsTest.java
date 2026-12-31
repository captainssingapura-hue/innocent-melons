package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.render.Lighting;
import com.example.fxsuite.vulkan.render.Shadowing;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What is asked of the light, written by one program, is asked again by another that is told it. */
class AskedInWordsTest {

    @Test
    void whatOneIsAskedAnotherIsToldInWords() {
        final Asked one = new Asked(1, false, new Asked.Sun(12.5, 230));
        one.night(true);
        one.steadied(false);
        one.clocked(true);
        one.quickened(7);
        one.shadowing(Shadowing.PICTURE);
        one.mirrored(false);
        one.lighting(Lighting.GLOW);
        one.brightness(new Asked.Brightness(true, true, -1.5, 0.1, false));
        one.almanac(new Asked.Almanac(46.7, 12.1, Instant.parse("2026-06-21T03:20:05Z"), ZoneId.of("Europe/Rome")));
        final Map<String, String> words = new AskedInWords(one).options();
        final Asked other = new Asked(1);
        words.forEach(System::setProperty);
        try {
            new AskedInWords(other).told("rays");
        } finally {
            words.keySet().forEach(System::clearProperty);
        }
        assertEquals(all(one), all(other));
        assertEquals(words, new AskedInWords(other).options());
    }

    private List<Object> all(final Asked asked) {
        return List.of(asked.shadowed(), asked.sun(), asked.night(), asked.steady(), asked.clocked(), asked.quickened(),
                asked.shadowing(), asked.mirrored(), asked.lighting(), asked.brightness(), asked.almanac());
    }
}
