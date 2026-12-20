package com.example.fxsuite.vulkan.develop;

import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * How much a frame of true brightness is exposed, as a photographer meters the light that falls on the scene and
 * then opens up or stops down by {@code stops}. The meter reads the light on a white card facing the frame's light,
 * its sun or moon and the sky's light together, and gives the exposure value at ISO 100 that a light meter
 * would ({@code ev}); light whose brightness is 1.2 times two to that power is the film's white. The meter's
 * constant is set so a grey card of 18% in the light it read comes out at the screen's middle grey, 118 of 255.
 *
 * <p>In dim light it is not opened up all the way: the eye does not make night into day, and neither does a good
 * photograph of one. Under an exposure value of nine it holds back, by up to {@link #DIMMED} stops under one of
 * minus three, so dusk is a little darker than day and moonlight darker still, while what is lit or glows stands
 * out. And it is never opened up past minus four, a dark night's, whatever little light there is.
 */
public record Exposure(double stops) {

    /** The meter's constant, lux: the usual for a flat sensor is some 250; set so a grey card comes out at 118. */
    private static final double METER = 273;
    /** The most it holds back in dim light, in stops. */
    private static final double DIMMED = 2.5;
    /** The light that is the film's white, as a share of two to the exposure value. */
    private static final double WHITE = 1.2;
    private static final double DARKEST = -4;
    private static final double BRIGHTEST = 18;

    /** Exposed as the meter says, neither opened up nor stopped down. */
    public Exposure() {
        this(0);
    }

    /** The exposure value at ISO 100 the frame lit by {@code light} is taken at, opened up by {@code stops}. */
    public double ev(final Light light) {
        return metered(light) - stops;
    }

    /** The exposure value the meter reads of the light {@code light}, held back in dim light, before any stops. */
    public double metered(final Light light) {
        final double met = light.sun().x() * 0.2126 + light.sun().y() * 0.7152 + light.sun().z() * 0.0722
                + seen(light.ambient());
        final double read = Math.clamp(Math.log(Math.max(met, 1e-9) * Math.PI * 100 / METER) / Math.log(2),
                DARKEST, BRIGHTEST);
        return held(read);
    }

    /**
     * An exposure value {@code read} as the meter would give it: held back by up to {@link #DIMMED} stops in dim
     * light, so the darker a scene, the darker it is shown.
     */
    public double held(final double read) {
        return read + DIMMED * eased(9, -3, read);
    }

    /** What light is multiplied by to be exposed at the exposure value {@code ev}, opened up by {@code stops}. */
    public double scale(final double ev) {
        return 1 / (WHITE * Math.pow(2, ev - stops));
    }

    /** What light of so many candelas a square metre is multiplied by to be exposed: one at the film's white. */
    public double scale(final Light light) {
        return 1 / (WHITE * Math.pow(2, ev(light)));
    }

    /** How bright {@code colour} is to the eye. */
    private double seen(final Vec3 colour) {
        return colour.x() * 0.2126 + colour.y() * 0.7152 + colour.z() * 0.0722;
    }

    /** From nothing at {@code from} to 1 at {@code to}, gently at each end; nothing before and 1 after. */
    private double eased(final double from, final double to, final double at) {
        final double t = Math.clamp((at - from) / (to - from), 0, 1);
        return t * t * (3 - 2 * t);
    }
}
