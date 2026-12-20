package com.example.fxsuite.vulkan.develop;

import com.example.fxsuite.vulkan.layout.Field;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.layout.Kind;
import com.example.fxsuite.vulkan.layout.Layout;
import com.example.fxsuite.vulkan.shade.Covered;
import com.example.fxsuite.vulkan.shade.Shader;

import java.util.ArrayList;
import java.util.List;

/**
 * A frame of true brightness made into a photograph: the looks that bring a wide picture onto what is shown. Going
 * down, each level is the one above it softened and halved; going up, each is softened again and added onto the one
 * above; so the first level comes to hold the picture's light spread wide, at {@code many} widths, each wider one
 * weighing half as much, the glow round whatever is bright. The last look lays that glow over the picture as much
 * as it is told ({@code glow}, a share), exposes it ({@link Exposure}), and brings it to the screen by the film
 * ({@link Film}).
 *
 * <p>Nothing is let past 30,000 candelas into the levels, so many of them added together stay within what a wide
 * picture keeps; and where no glow is asked the levels are not read at all.
 */
public record Developed(int many) {

    /** The brightest that is let into the levels, candelas a square metre. */
    private static final String MOST = "30000.0";
    /**
     * How much each level adds onto the one above it, of what it holds: so each wider spread of the glow is half as
     * strong as the one within it, and the glow falls away from what is bright as a lens's does, not evenly.
     */
    private static final double WIDER = 0.5;

    public Developed {
        if (many < 1) {
            throw new IllegalArgumentException("a glow is spread over a level or more, not " + many);
        }
    }

    /** The look going down: what it is told, and that it reads one picture. */
    public Covered down() {
        return new Covered(new Layout("Down", List.of(new Field("spread", Kind.REAL))), 1);
    }

    /** The look going up. */
    public Covered up() {
        return new Covered(new Layout("Up", List.of(new Field("spread", Kind.REAL), new Field("weight", Kind.REAL))),
                1);
    }

    /** The last look: what it is told, and that it reads the picture and the first level. */
    public Covered last() {
        return new Covered(new Layout("Last", List.of(new Field("exposed", Kind.REAL), new Field("glow", Kind.REAL),
                new Field("levels", Kind.REAL))), 2);
    }

    /** The shader of the look going down: four readings a level's pixel apart round each, each four pixels. */
    public Shader downward() {
        return down().fragment(List.of(
                "vec2 pixel = told.spread / vec2(textureSize(picture0, 0));",
                "vec3 sum = texture(picture0, along + pixel * vec2(-1.0, -1.0)).rgb"
                        + " + texture(picture0, along + pixel * vec2(1.0, -1.0)).rgb",
                "    + texture(picture0, along + pixel * vec2(-1.0, 1.0)).rgb"
                        + " + texture(picture0, along + pixel * vec2(1.0, 1.0)).rgb;",
                "shown = vec4(min(sum * 0.25, vec3(" + MOST + ")), 1.0);"));
    }

    /** The shader of the look going up: nine readings round each pixel, weighed as a tent, added on. */
    public Shader upward() {
        return up().fragment(List.of(
                "vec2 pixel = told.spread / vec2(textureSize(picture0, 0));",
                "vec3 sum = vec3(0.0);",
                "for (int across = -1; across <= 1; across++) {",
                "    for (int down = -1; down <= 1; down++) {",
                "        float weight = (2.0 - abs(float(across))) * (2.0 - abs(float(down)));",
                "        sum += weight * texture(picture0, along + pixel * vec2(across, down)).rgb;",
                "    }",
                "}",
                "shown = vec4(min(sum / 16.0 * told.weight, vec3(" + MOST + ")), 1.0);"));
    }

    /** The shader of the last look. */
    public Shader lastly() {
        final List<String> lines = new ArrayList<>(List.of(
                "vec3 light = min(texture(picture0, along).rgb, vec3(65504.0));",
                "if (told.glow > 0.0) {",
                "    light = mix(light, texture(picture1, along).rgb / told.levels, told.glow);",
                "}",
                "vec3 exposed = max(light * told.exposed, vec3(0.0));"));
        lines.addAll(new Film().written("exposed"));
        return last().fragment(lines);
    }

    /**
     * The look that gathers a picture made several times over: it reads the picture, each pixel exactly as it is, and
     * gives a share of it, to be added to what was gathered before or to begin it.
     */
    public Covered gathering() {
        return new Covered(new Layout("Gathered", List.of(new Field("share", Kind.REAL))), 1);
    }

    /** The shader of the look that gathers. */
    public Shader gathered() {
        return gathering().fragment(List.of("shown = vec4(texelFetch(picture0, ivec2(gl_FragCoord.xy), 0).rgb"
                + " * told.share, 1.0);"));
    }

    /** What the look that gathers is told: to give {@code share} of what it reads. */
    public Filling gathered(final double share) {
        return new Filling(gathering().told()).with("share", share);
    }

    /** What the look going down is told. */
    public Filling downwards() {
        return new Filling(down().told()).with("spread", 1);
    }

    /** What the look going up is told. */
    public Filling upwards() {
        return new Filling(up().told()).with("spread", 1).with("weight", WIDER);
    }

    /**
     * What the last look is told: light is multiplied by {@code exposed} ({@link Exposure#scale}), and the glow laid
     * over it as a share {@code glow} of it, from nothing to one.
     */
    public Filling lastly(final double exposed, final double glow) {
        return new Filling(last().told()).with("exposed", exposed).with("glow", glow)
                .with("levels", (1 - Math.pow(WIDER, many)) / (1 - WIDER));
    }
}
