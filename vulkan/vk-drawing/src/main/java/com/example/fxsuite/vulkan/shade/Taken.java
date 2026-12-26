package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Writing;
import com.example.fxsuite.vulkan.view.Plane;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A look made for baking: {@code surface} drawn through a plane ({@link Plane}) so that each pixel says {@code what} of
 * the thing there where an ordinary look says how it is lit. No light, sky, shadow or mirror has any part in it. The
 * surface is worked out by its own terms, as they stand; so what is baked is what is drawn, and a pattern finer than a
 * pixel is its average as ever. What draws with it draws on a picture that is solid all over: a pixel the thing covers
 * is left not solid, so that where the thing is told apart from where it is not.
 *
 * <p>Three numbers are drawn of the thing's shape: how high it is, in two parts, so many of 255 and what is left over;
 * and how much of the open sky it sees. That is asked by rays, where {@code laid} lets a look ask any, of what is
 * gathered to stand: so many from each pixel over the half of all ways that its surface faces, the more the nearer
 * straight out, so that each stands for as much of the light an even sky gives a matt surface; and the share of them
 * that meet nothing within the reach the frame says. The ways are always the same ones: {@code across} by
 * {@code across} neighbouring pixels, which come to one point of a bake, each ask {@link #RAYS} of one even spread of
 * them all, so nothing here is by chance. Where no look asks rays, all of the sky is seen everywhere. How high the
 * horizon is, one way along the plane and the other, is asked by rays too, rising evenly from the plane to straight out
 * of it.
 */
public record Taken(Laid laid, Surface surface, What what, int across) {

    /** What is drawn at once: up to three numbers of what a bake says of a point, for the facts it is asked. */
    public enum What {
        /** The surface's own colour, before any light. */
        COLOUR,
        /** Which way it faces, by the plane's own ways, each number a half and a half of itself. */
        FACING,
        /** How high it is, and how much of the open sky it sees. */
        SHAPE,
        /** How high its horizon is to the right along the plane and to the left. */
        SIDES,
        /** How high it is up the plane and down it. */
        ENDS;

        /** Whether rays are asked for it. */
        public boolean asks() {
            return this == SHAPE || this == SIDES || this == ENDS;
        }
    }

    /** How many rays each pixel sends over the open sky, and how many up each of two ways for how high a horizon is. */
    public static final int RAYS = 16;
    public static final int RISING = 8;

    private static final String SHOWN = "    shown = vec4(%s, 0.0);";
    /** How far round from one ray of an even spread the next is, in radians. */
    private static final String ROUND = "2.399963229728653";

    public Taken {
        if (surface.seenThrough()) {
            throw new IllegalArgumentException("what is seen through is not baked: it hides what is behind it only in"
                    + " part");
        }
        if (across < 1) {
            throw new IllegalArgumentException("a point of a bake is one pixel or more each way: " + across);
        }
    }

    /** The shader run for each point of the mesh: as for any look. */
    public Shader vertex() {
        return new Look(laid, surface).vertex();
    }

    /**
     * What a frame drawn with such looks is told, to draw {@code part}, all or a part of {@code whole}, things standing
     * from the middle of {@code whole}; its rays reaching {@code reach} centimetres.
     */
    public Filling framed(final Plane whole, final Plane part, final double eased, final double reach) {
        final double[] none = {0, 0, 0};
        return new Filling(laid.frame()).with("seen", part.seen(whole).columns())
                // where the sun's turning is told a lit frame, the plane's own is told here
                .with("beam", whole.turned().columns())
                .with("rays", eased, reach)
                .with("sunTowards", 0, -1, 0).with("sun", none).with("ambient", none).with("sky", none)
                .with("ground", none).with("eased", 0, 0).with("mirrors", 0).with("bright", 0).with("eye", none)
                .with("lamps", 0, 0, 0, 0);
    }

    /** The shader run for each pixel the mesh covers. */
    public Shader fragment() {
        final Look look = new Look(laid, surface);
        final Seen seen = new Seen();
        final Writing writing = new Writing();
        final Optional<String> said = look.faced().map(writing::named);
        final String own = what == What.COLOUR ? writing.named(surface.colour().node().folded()) : "";
        final List<String> lines = look.declared();
        lines.add("layout(location = 0) out vec4 shown;");
        lines.addAll(writing.declared());
        lines.add("void main() {");
        lines.add("    float " + seen.coversName() + " = length(fwidth(" + seen.atName() + ")) * draw.coarsened;");
        lines.add("    vec3 " + seen.spreadsName() + " = fwidth(" + seen.atName() + ") * draw.coarsened;");
        writing.lines().forEach(line -> lines.add("    " + line));
        lines.add("    vec3 way = normalize(" + said.orElse("faces") + ");");
        lines.addAll(switch (what) {
            case COLOUR -> List.of(SHOWN.formatted("clamp(" + own + ", 0.0, 1.0)"));
            case FACING -> List.of(SHOWN.formatted("0.5 + 0.5 * (mat3(frame.beam) * way)"));
            case SHAPE -> shape();
            case SIDES -> horizon("vec3(1.0, 0.0, 0.0)");
            case ENDS -> horizon("vec3(0.0, 1.0, 0.0)");
        });
        lines.add("}");
        return new Shader(Stage.FRAGMENT, look.wearable(String.join("\n", lines) + "\n"));
    }

    private List<String> shape() {
        final List<String> lines = new ArrayList<>(List.of(
                // how deep a pixel is drawn is how high the thing is there, as the plane has it
                "    float high = clamp(gl_FragCoord.z, 0.0, 1.0) * 255.0;",
                "    float open = 1.0;"));
        if (laid.rays()) {
            lines.addAll(asked());
        }
        lines.add(SHOWN.formatted("floor(high) / 255.0, fract(high), open"));
        return lines;
    }

    /**
     * How high the point's horizon is along {@code toward}, one of the plane's own ways, and along the other way about:
     * the share, of rays rising evenly from the plane to straight out of it that way, that meet something; nothing,
     * where no look asks rays.
     */
    private List<String> horizon(final String toward) {
        if (!laid.rays()) {
            return List.of(SHOWN.formatted("0.0, 0.0, 0.0"));
        }
        final List<String> lines = new ArrayList<>(plain());
        lines.addAll(List.of(
                "    vec3 along = " + toward + " * mat3(frame.beam);",
                "    vec3 outward = vec3(0.0, 0.0, 1.0) * mat3(frame.beam);",
                "    ivec2 met = ivec2(0);",
                "    for (int ray = 0; ray < " + 2 * RISING + "; ray++) {",
                "        float rises = (float((ray / 2) * " + across * across + " + first) + 0.5) / " + RISING * across
                        * across + ".0 * 1.5707963267948966;",
                "        vec3 toward = along * (ray % 2 == 0 ? cos(rises) : -cos(rises)) + outward * sin(rises);",
                "        bool hidden = dot(toward, plain) <= 0.0;",
                "        if (!hidden) {"));
        lines.addAll(sent());
        lines.addAll(List.of(
                "            hidden = !free;",
                "        }",
                "        met[ray % 2] += hidden ? 1 : 0;",
                "    }",
                SHOWN.formatted("vec2(met) / " + RISING + ".0, 0.0")));
        return lines;
    }

    /** What every ray is sent by: the way the triangle itself faces, and which of its neighbours the pixel is. */
    private List<String> plain() {
        return List.of(
                "    vec3 plain = normalize(cross(dFdx(from), dFdy(from)));",
                "    plain = dot(plain, way) < 0.0 ? -plain : plain;",
                "    ivec2 pixel = ivec2(gl_FragCoord.xy) % " + across + ";",
                "    int first = pixel.y * " + across + " + pixel.x;");
    }

    /** A ray sent from the point {@code toward} some way: whether it is {@code free}, meeting nothing in reach. */
    private List<String> sent() {
        return List.of(
                "            rayQueryEXT asks;",
                "            rayQueryInitializeEXT(asks, standing, gl_RayFlagsTerminateOnFirstHitEXT"
                        + " | gl_RayFlagsOpaqueEXT, 0xFF, from + plain * frame.rays.x, 0.0, toward, frame.rays.y);",
                "            while (rayQueryProceedEXT(asks)) {",
                "            }",
                "            bool free = rayQueryGetIntersectionTypeEXT(asks, true)"
                        + " == gl_RayQueryCommittedIntersectionNoneEXT;");
    }

    /** How much of the open sky the point sees, asked by rays. */
    private List<String> asked() {
        final int pixels = across * across;
        final List<String> lines = new ArrayList<>(plain());
        lines.addAll(List.of(
                "    vec3 side = normalize(abs(way.y) < 0.9 ? cross(vec3(0.0, 1.0, 0.0), way)"
                        + " : cross(vec3(0.0, 0.0, 1.0), way));",
                "    vec3 over = cross(way, side);",
                "    int sent = 0;",
                "    int seen = 0;",
                "    for (int ray = 0; ray < " + RAYS + "; ray++) {",
                "        float which = float(ray * " + pixels + " + first) + 0.5;",
                "        float out2 = which / " + RAYS * pixels + ".0;",
                "        float aside = sqrt(out2);",
                "        vec3 toward = side * (aside * cos(which * " + ROUND + ")) + over * (aside * sin(which * "
                        + ROUND + ")) + way * sqrt(1.0 - out2);",
                // under the triangle itself a ray only meets its own flat piece of a round thing
                "        if (dot(toward, plain) > 0.0) {"));
        lines.addAll(sent());
        lines.addAll(List.of(
                "            sent++;",
                "            seen += free ? 1 : 0;",
                "        }",
                "    }",
                "    open = sent > 0 ? float(seen) / float(sent) : 0.0;"));
        return lines;
    }
}
