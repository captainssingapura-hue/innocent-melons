package com.example.fxsuite.vulkan.develop;

import com.example.fxsuite.vulkan.layout.Field;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.layout.Kind;
import com.example.fxsuite.vulkan.layout.Layout;
import com.example.fxsuite.vulkan.shade.Covered;
import com.example.fxsuite.vulkan.shade.Shader;

import java.util.List;

/**
 * The looks that read how bright the picture in view is, as a camera's meter reads through its lens: the first
 * reads the wide picture onto a small one, each pixel of it the light of its part of the picture, from sixteen
 * readings over the part; the second brings each small picture onto one half as wide and tall, down to one pixel.
 * What that pixel holds, read back ({@link Viewed}): the mean of the logarithm of the light, weighed more toward the
 * middle of the picture, so its geometric mean; and the logarithm of the light of the brightest part of the picture
 * an eighth of its width across and a quarter of its height, its light evened over all of it and weighed as the mean
 * is: so a small bright thing (a far sign, a lamp, the letters over a peak) sets the exposure little, a lit shopfront
 * filling a good part of the view a good deal, and one in a corner less than one in the middle.
 *
 * <p>Each reading is held to between {@link #FLOOR} and {@link #CEILING} doublings of a candela a square metre
 * before its logarithm is taken, so a few pixels of the sun's face or of black do not drag the mean far. In the
 * pixel the first number is the weighed logarithms, the second the brightest part's, the third the weighed light
 * evened, the last the weights.
 */
public record Metered() {

    /** The least and most light a reading is held to, as doublings of a candela a square metre. */
    private static final double FLOOR = -16;
    private static final double CEILING = 16;

    /** The first look: what it is told, and that it reads one picture. */
    public Covered first() {
        return new Covered(new Layout("Metering", List.of(new Field("floor", Kind.REAL),
                new Field("ceiling", Kind.REAL))), 1);
    }

    /** The second look. */
    public Covered reduce() {
        return new Covered(new Layout("Reducing", List.of(new Field("kept", Kind.REAL))), 1);
    }

    /** The first look's shader. */
    public Shader firstly() {
        return first().fragment(List.of(
                "vec2 cell = 1.0 / vec2(64.0, 32.0);",
                "vec3 sum = vec3(0.0);",
                "for (int across = 0; across < 4; across++) {",
                "    for (int down = 0; down < 4; down++) {",
                "        vec2 at = along + cell * (vec2(across, down) - 1.5) / 4.0;",
                "        sum += min(texture(picture0, at).rgb, vec3(65504.0));",
                "    }",
                "}",
                "float light = dot(sum / 16.0, vec3(0.2126, 0.7152, 0.0722));",
                "float logged = clamp(log2(max(light, 1e-9)), told.floor, told.ceiling);",
                "vec2 off = (along - 0.5) * 2.0;",
                "float weight = exp(-dot(off, off));",
                "shown = vec4(weight * logged, -100.0, min(light, 30000.0) * weight, weight);"));
    }

    /** The second look's shader: four pixels into one, the weighed sums and weights evened, the brightest kept. */
    public Shader reduced() {
        return reduce().fragment(List.of(
                "ivec2 size = textureSize(picture0, 0) - 1;",
                "ivec2 at = ivec2(gl_FragCoord.xy) * 2;",
                "vec4 a = texelFetch(picture0, min(at, size), 0);",
                "vec4 b = texelFetch(picture0, min(at + ivec2(1, 0), size), 0);",
                "vec4 c = texelFetch(picture0, min(at + ivec2(0, 1), size), 0);",
                "vec4 d = texelFetch(picture0, min(at + ivec2(1, 1), size), 0);",
                "float region = (a.z + b.z + c.z + d.z) * 0.25;",
                "float brightest = max(max(a.y, b.y), max(c.y, d.y));",
                "if (size.x < 16) {",
                "    brightest = max(brightest, log2(max(region, 1e-9)));",
                "}",
                "shown = vec4((a.x + b.x + c.x + d.x) * 0.25 * told.kept, brightest, region,",
                "    (a.w + b.w + c.w + d.w) * 0.25 * told.kept);"));
    }

    /** What the first look is told. */
    public Filling metering() {
        return new Filling(first().told()).with("floor", FLOOR).with("ceiling", CEILING);
    }

    /** What the second look is told. */
    public Filling reducing() {
        return new Filling(reduce().told()).with("kept", 1);
    }
}
