package com.example.fxsuite.vulkan.develop;

import java.util.List;

/**
 * How light, once exposed, comes out on the screen: a film's curve, then the screen's own encoding. Written here
 * once, both as what the last look's shader does and as Java, so what a test expects is worked out the same way.
 *
 * <p>The curve is the one Narkowicz fitted to the Academy's film look (ACES), as Unreal's own filmic tone mapper
 * has it, more or less: a toe that keeps the shadows deep, nearly straight through the middle, and a shoulder that
 * brings everything brighter on to white gently and never cuts it off. It is worked out colour by colour, so a
 * bright colour runs toward white as its brightest parts come up to it, as a photograph's does, and goes pale
 * rather than being cut off flat. A grey card's light, exposed to 0.13, comes out at 0.18; twice as much light
 * comes out at about 0.32; forty times, nearly white.
 *
 * <p>The encoding is the screen's own (sRGB): the screen takes what it is given as so encoded, so a share of light
 * of 0.18 is given as 118 of 255. Nothing else would show a share of light as that share.
 */
public record Film() {

    /** What exposed light {@code x} comes out as on the film's curve: a share of the screen's whitest light. */
    public double curved(final double x) {
        final double at = Math.max(x, 0);
        return Math.clamp(at * (2.51 * at + 0.03) / (at * (2.43 * at + 0.59) + 0.14), 0, 1);
    }

    /** A share of the screen's whitest light, as the screen takes it: from nothing to one. */
    public double encoded(final double share) {
        return share <= 0.0031308 ? 12.92 * share : 1.055 * Math.pow(share, 1 / 2.4) - 0.055;
    }

    /** What exposed light {@code x} is given to the screen as, of 255. */
    public long shown(final double x) {
        return Math.round(255 * encoded(curved(x)));
    }

    /** The same, written in the shader's language: {@code exposed} curved and encoded, as {@code shown}'s colour. */
    public List<String> written(final String exposed) {
        return List.of(
                "vec3 film = clamp((" + exposed + " * (2.51 * " + exposed + " + 0.03)) / (" + exposed + " * (2.43 * "
                        + exposed + " + 0.59) + 0.14), 0.0, 1.0);",
                "vec3 encoded = mix(film * 12.92, 1.055 * pow(film, vec3(1.0 / 2.4)) - 0.055,"
                        + " step(vec3(0.0031308), film));",
                "shown = vec4(encoded, 1.0);");
    }
}
