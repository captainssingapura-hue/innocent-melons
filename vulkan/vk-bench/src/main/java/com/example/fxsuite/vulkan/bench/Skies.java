package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.sky.Heavens;
import com.example.fxsuite.vulkan.sky.Site;
import com.example.fxsuite.vulkan.sky.Sky;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.worked.Daylight;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The light and the sky of each frame of a walk, as the JavaFX window last asked for them: by hand, the sun where
 * its two sliders put it, by day or by night; or by the almanac and the clock, the sun and the moon where they
 * truly stand over a place on the Earth at a moment, the moment running on from where it was set as fast as the
 * clock is asked to run.
 *
 * <p>The clock is driven by the simulation's own steps, not by how long frames take, so a run told the same things
 * comes to the same moment. The world's ahead, the way the avatar faces when it starts, is north, and its right is
 * east. The place walked is level grass: what a metal mirrors from below is that grass, as the hour lights it.
 */
public final class Skies {

    private static final double BILLION = 1e9;
    /** The sign for degrees. */
    private static final char DEGREE = 0xb0;

    /** How far under level the sun or the moon is still drawn, degrees, and under how high the sun reddens. */
    private static final double UNDER = -1;
    private static final double REDDENS = 12;

    private final Vec3 moon = new Vec3(0.93, 0.94, 0.96);
    private final Asked asked;
    /** The bench's day and its night, each over grass as it lights it. */
    private final Daylight day;
    private final Daylight night;
    /** What the clock last began from, and the moment it has come to since. */
    private Asked.Almanac began;
    private Instant now;

    /** The skies {@code asked} asks for. */
    public Skies(final Asked asked) {
        final Daylight plain = new Daylight();
        final Daylight dark = plain.night();
        this.asked = asked;
        this.day = new Daylight(plain.light().over(new Vec3(0.48, 0.55, 0.37)), plain.sky());
        this.night = new Daylight(dark.light().over(new Vec3(0.09, 0.12, 0.10)), dark.sky());
        this.began = asked.almanac();
        this.now = began.begins();
    }

    /**
     * The clock taken on by {@code seconds} of the simulation's time: so many seconds, times as fast as it is asked
     * to run. Asked to begin again, it begins again from the moment asked.
     */
    public void stepped(final double seconds) {
        if (asked.almanac() != began) {
            began = asked.almanac();
            now = began.begins();
        }
        now = now.plusNanos(Math.round(seconds * asked.quickened() * BILLION));
    }

    /** The moment the clock has come to. */
    public Instant now() {
        return now;
    }

    /** The place the clock began at: what the sky is reckoned over, and where an invented land is taken to lie. */
    public Site site() {
        return new Site(began.latitude(), began.longitude());
    }

    /** Where the sun and the moon stand at that moment, over the place the clock began at. */
    public Sky sky() {
        return new Heavens(new Site(began.latitude(), began.longitude())).at(now);
    }

    /** This frame's light and sky. */
    public Daylight lit() {
        if (asked.clocked()) {
            return day.under(sky(), night);
        }
        final Daylight time = asked.night() ? night : day;
        final Light set = time.light().sunAt(asked.sun().high(), asked.sun().round());
        return new Daylight(set, time.sky());
    }

    /**
     * The sun and the moon as they are seen in this frame's sky. By the clock, each that is up, or no more than a
     * degree under level, where it truly stands, the moon as much lit as it is and paler by day; set by hand, the
     * one that lights the frame, where it is set: the sun, or by night the moon, at the full.
     */
    public List<Orb> orbs() {
        if (!asked.clocked()) {
            final Vec3 toward = toward(asked.sun().high(), asked.sun().round());
            return List.of(asked.night() ? new Orb(toward, moon, 1, toward) : new Orb(toward,
                    sun(asked.sun().high()), 1, toward));
        }
        final Sky sky = sky();
        final Vec3 sun = toward(sky.sun().high(), sky.sun().round());
        final List<Orb> seen = new ArrayList<>();
        if (sky.sun().high() > UNDER) {
            seen.add(new Orb(sun, sun(sky.sun().high()), 1, sun));
        }
        if (sky.moon().high() > UNDER) {
            final Vec3 pale = sky.sun().up() ? moon.plus(lit().sky()).times(0.5) : moon;
            seen.add(new Orb(toward(sky.moon().high(), sky.moon().round()), pale, sky.moonLit(), sun));
        }
        return seen;
    }

    /** The way to what stands {@code high} degrees above level and {@code round} degrees round. */
    private Vec3 toward(final double high, final double round) {
        return day.light().sunAt(high, round).sunTowards().times(-1);
    }

    /** The sun's own colour as it is seen so high: white with a little yellow, and orange near the level. */
    private Vec3 sun(final double high) {
        final double low = 1 - Math.clamp(high / REDDENS, 0, 1);
        return new Vec3(1, 0.98 - 0.4 * low, 0.9 - 0.62 * low);
    }

    /** The moment by the place's clocks, and where the sun and the moon stand at it, said in two lines. */
    public String said() {
        final Sky sky = sky();
        return DateTimeFormatter.ofPattern("EEE d MMM uuuu HH:mm", Locale.ENGLISH).format(now.atZone(began.zone()))
                + " (" + began.zone() + ")\n"
                + String.format(Locale.ENGLISH, "Sun %.0f%c up, %.0f%c round. Moon %.0f%c up, %.0f%% lit",
                        sky.sun().high(), DEGREE, sky.sun().round(), DEGREE, sky.moon().high(), DEGREE,
                        100 * sky.moonLit());
    }
}
