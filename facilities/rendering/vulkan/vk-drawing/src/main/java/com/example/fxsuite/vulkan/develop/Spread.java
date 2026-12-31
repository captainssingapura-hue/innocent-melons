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
 * Light spread under a surface, as it is under skin: light that falls on skin goes a few millimetres in and comes out
 * round where it fell, red furthest, so shade on skin has soft, reddish edges while everything beside it stays as
 * sharp as it is. It is done on the finished scene, before anything is made of it: wherever a pixel says its surface
 * spreads light ({@link com.example.fxsuite.vulkan.term.Surface#scattering}), its light is evened with its
 * neighbours' along one way of the picture, as far as so many centimetres of the surface reach there, and then the
 * same along the other. A neighbour counts only if it spreads light too and lies about as deep, so nothing is
 * smeared across an outline, and what does not spread light is not touched at all.
 *
 * <p>The glint off the top of such a surface never went under it, and is where its pores and creases show: so a
 * pixel says how bright that is, it is left out of what is evened, and put back as it was.
 *
 * <p>One look, drawn twice: told to go across, then down. It reads the scene's colours, whose fourth number is one
 * unless light spreads under the pixel's surface, and then less than nothing: one and its glint's brightness, taken
 * from nothing. And the scene's depths, one for the nearest the camera sees down to
 * nothing.
 *
 * @param reach how far red light spreads under the surface, centimetres; green and blue go less far
 */
public record Spread(double reach) {

    /** How many neighbours are read to each side. */
    private static final int EACH_SIDE = 9;
    /** How far green and blue spread, of how far red does; and how wide each is, of how far it reaches. */
    private static final String SHARES = "vec3(1.0, 0.42, 0.25)";
    private static final String WIDTH = "0.33";
    /** How much deeper or nearer a neighbour may lie and still count, centimetres. */
    private static final double APART = 2.5;

    public Spread {
        if (!(reach > 0)) {
            throw new IllegalArgumentException("light spreads some way under a surface: " + reach);
        }
    }

    /** Light under skin: red some four millimetres at the furthest, most of it far nearer. */
    public Spread() {
        this(0.4);
    }

    /** The look: what it is told, and that it reads the scene's colours and its depths. */
    public Covered covered() {
        return new Covered(new Layout("Spread", List.of(new Field("way", Kind.PAIR), new Field("lens", Kind.REAL),
                new Field("near", Kind.REAL), new Field("reach", Kind.REAL), new Field("apart", Kind.REAL))), 2);
    }

    /** Its shader. */
    public Shader spreading() {
        final List<String> body = new ArrayList<>(List.of(
                "vec4 here = texture(picture0, along);",
                "float depth = texture(picture1, along).r;",
                "shown = here;",
                "if (here.a >= 0.0 || depth <= 0.0) {",
                "    return;",
                "}",
                "float away = told.near / depth;",
                // how many pixels the reach is, where the surface is this far off
                "float pixels = told.reach * told.lens / away;",
                "if (pixels < 0.7) {",
                "    return;",
                "}",
                "vec2 size = vec2(textureSize(picture0, 0));",
                "vec2 step = told.way * pixels / size;",
                // the glint off the surface's top is no part of what spreads: taken out, and put back as it was
                "float glint = -here.a - 1.0;",
                "vec3 sum = (here.rgb - glint) * 0.5;",
                "vec3 weighed = vec3(0.5);",
                "for (int at = -" + EACH_SIDE + "; at <= " + EACH_SIDE + "; at++) {",
                "    if (at == 0) {",
                "        continue;",
                "    }",
                // a neighbour is read whole, at its own middle: read between two, one that spreads no light would
                // be let in by half
                // neighbours are read closer together near the pixel, where most of the light comes from
                "    float far = float(at) / " + EACH_SIDE + ".0;",
                "    far *= abs(far);",
                "    vec2 there = (floor((along + step * far) * size) + 0.5) / size;",
                "    vec4 beside = texture(picture0, there);",
                "    float deep = told.near / max(texture(picture1, there).r, 1e-9);",
                "    float counts = (beside.a < -0.5 ? 1.0 : 0.0) * clamp(1.0 - abs(deep - away) / told.apart, 0.0, 1.0);",
                "    vec3 off = vec3(far) / (" + SHARES + " * " + WIDTH + ");",
                // each stands for as much of the way as lies between it and the next, which grows outward
                "    vec3 weight = exp(-0.5 * off * off) * counts * abs(float(at));",
                "    sum += (beside.rgb + beside.a + 1.0) * weight;",
                "    weighed += weight;",
                "}",
                "shown = vec4(max(sum / weighed, 0.0) + glint, here.a);"));
        return covered().fragment(body);
    }

    /**
     * What it is told to spread light {@code across} the picture or down it: {@code tall} being how many pixels high
     * the picture is, {@code fieldOfView} how wide the camera sees from top to bottom in degrees and {@code near} how
     * near it begins to see, centimetres.
     */
    public Filling told(final boolean across, final int tall, final double fieldOfView, final double near) {
        final double lens = tall / (2 * Math.tan(Math.toRadians(fieldOfView) / 2));
        return new Filling(covered().told()).with("way", across ? 1 : 0, across ? 0 : 1).with("lens", lens)
                .with("near", near).with("reach", reach).with("apart", APART);
    }
}
