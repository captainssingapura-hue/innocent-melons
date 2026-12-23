package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.term.Averaged;
import com.example.fxsuite.vulkan.term.Node;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Worn;
import com.example.fxsuite.vulkan.term.Writing;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * How a thing looks, whole: a surface, and the two shaders that draw it, written here from the layouts and the
 * surface's terms. The vertex shader places each point as the camera sees it and hands on what the fragment shader
 * reads; the fragment shader works the surface's colour out at each pixel and lights it, having looked up in the
 * sun's own picture of the frame how much of the sun reaches the pixel. Their declarations are made
 * from the layouts, and what one hands on is what the other takes, since both are made from the one layout. Only a
 * look laid out to read pictures ({@link Laid#picturing}) is bound the list of them, and hands on which of it the thing
 * drawn wears: the copy's own, or the draw's; and that only where its surface does read one, else it is laid out to
 * read none.
 */
public record Look(Laid laid, Surface surface) {

    private static final String VERSION = "#version 450";
    private static final String FRAME = "frame";
    private static final String DRAW = "draw";
    private static final String DEPTHS = "depths";
    /** What a look that asks rays is written in: the version and the extension that have them. */
    private static final String RAYED = "#version 460\n#extension GL_EXT_ray_query : require\n"
            + "#extension GL_EXT_ray_tracing_position_fetch : require";
    private static final String STANDING = "standing";
    private static final String ANSWERS = "answers";
    /** What has a shader read one picture of a list, and another in the pixel beside it. */
    private static final String LISTED = "#extension GL_EXT_nonuniform_qualifier : require";

    public Look {
        // asked now: the vertex shader's own lines name these, so a layout without one is refused here
        laid.point().field("point");
        laid.point().field("facing");
        laid.point().field("on");
        laid.passed().field("at");
        laid.frame().field("seen");
        laid.draw().field("placed");
        laid.copy().field("copied");
        laid.draw().field("coarsened");
        laid.draw().field("tint");
        laid.draw().field("wears");
        laid.copy().field("wears");
        laid.frame().field("beam");
        laid.frame().field("eased");
        laid.frame().field("rays");
        // a surface that reads none is drawn by the very look it would be if no look read any
        if (laid.pictures() && !new Written(new Lit(laid.passed(), laid.frame(), FRAME), surface).reads()) {
            laid = laid.picturing(false);
        }
    }

    /** The light on the surface at a point, as an expression: what the fragment shader is written from. */
    public Node lit() {
        return lighting().of(surface).node().folded();
    }

    /**
     * How much of what is behind the surface it hides at a point, as an expression: one everywhere, unless the
     * surface is seen through.
     */
    public Node hides() {
        return lighting().hides(surface).node().folded();
    }

    /**
     * Whether what is drawn with this look is mixed with what is already drawn, not written over it: so for a
     * surface that is seen through. Such a thing is drawn after everything it may be seen in front of.
     */
    public boolean mixed() {
        return surface.seenThrough();
    }

    /**
     * Which way the surface says it faces at a point, one long, as an expression, where it says so for itself: to be
     * worked out before {@link #lit}, which reads it. Nothing, for a surface that faces as the thing's form does.
     */
    public Optional<Node> faced() {
        return surface.faces().map(said -> said.unit().node().folded());
    }

    /** The lighting, for whoever works {@link #lit} out in Java and has to give it what it reads. */
    public Lit lighting() {
        return new Lit(laid.passed(), laid.frame(), FRAME);
    }

    /** The shader run for each point of the mesh. */
    public Shader vertex() {
        final List<String> lines = new ArrayList<>(List.of(VERSION));
        lines.addAll(new Declared(laid.point()).taken());
        lines.addAll(new Declared(laid.heededCopy()).takenFrom(laid.copyPlace()));
        lines.addAll(new Declared(laid.frame()).block(laid.frameBound(), FRAME));
        lines.addAll(new Declared(laid.heeded()).pushed(DRAW));
        lines.addAll(new Declared(laid.passed()).handedOn());
        if (laid.pictures()) {
            lines.add(worn("out"));
        }
        lines.addAll(List.of(
                "void main() {",
                "    vec4 seenFrom = draw.placed * (copied * vec4(point, 1.0));",
                "    at = on;",
                "    faces = mat3(draw.placed) * (mat3(copied) * facing);",
                "    from = seenFrom.xyz;",
                "    gl_Position = frame.seen * seenFrom;"));
        if (laid.pictures()) {
            lines.add("    " + new Worn().wornName() + " = wears > 0.0 ? wears : draw.wears;");
        }
        lines.add("}");
        return new Shader(Stage.VERTEX, String.join("\n", lines) + "\n");
    }

    /** What is written of a surface that is lit as {@code lighting} has it, and whether any of it reads a picture. */
    private record Written(Lit lighting, Surface surface) {

        private boolean reads() {
            final Writing writing = new Writing();
            writing.named(lighting.of(surface).node().folded());
            writing.named(lighting.hides(surface).node().folded());
            surface.faces().ifPresent(said -> writing.named(said.node().folded()));
            return writing.lines().stream().anyMatch(line -> line.contains(new Worn().picturesName() + "["));
        }
    }

    /** Which picture the thing wears, one for the whole of a triangle, handed {@code way} after all else handed on. */
    private String worn(final String way) {
        return "layout(location = " + laid.passed().fields().size() + ") flat " + way + " float " + new Worn()
                .wornName() + ";";
    }

    /** The shader run for each pixel the mesh covers. */
    public Shader fragment() {
        final Seen seen = new Seen();
        final Writing writing = new Writing();
        final String lit = writing.named(lit());
        // lit truly apart, written by itself in its own branch, so nothing of it is shared with what is lit as it
        // always was, and that is worked out exactly as it always was
        final Writing brightly = new Writing("b");
        final String truly = brightly.named(lighting().truly(surface).node().folded());
        // and what lights near it give it, apart again, for a look built to draw with lights
        final Writing lamply = new Writing("l");
        final String lamped = lamply.named(lighting().lamped(surface).node().folded());
        // and which way the surface says it faces, where it does, before anything the light does is worked out
        final Writing facing = new Writing("f");
        final Optional<String> said = faced().map(facing::named);
        final List<String> lines = declared();
        // whether it is built to draw on wide colours, the picture of a frame whose brightness is true: told as it is
        // built, so what is not for the one is left out of the other altogether
        lines.add("layout(constant_id = 0) const bool WIDE = false;");
        // and whether it is built to be lit by lights, on wide colours: as told as it is built
        lines.add("layout(constant_id = 1) const bool LAMPS = false;");
        lines.add("layout(location = 0) out vec4 shown;");
        lines.addAll(writing.declared());
        if (!writing.declared().containsAll(facing.declared())) {
            lines.addAll(facing.declared());
        }
        if (!writing.declared().containsAll(brightly.declared())
                || !writing.declared().containsAll(lamply.declared())) {
            throw new IllegalStateException("what is lit truly declares nothing that what is lit as it was does not");
        }
        lines.add("void main() {");
        lines.add("    float " + seen.coversName() + " = length(fwidth(" + seen.atName() + ")) * draw.coarsened;");
        facing.lines().forEach(line -> lines.add("    " + line));
        final String faces = lighting().faces(surface);
        said.ifPresent(name -> lines.add("    vec3 " + faces + " = " + name + ";"));
        // where the sun's own picture has the point, eased a little the way its surface faces and toward the sun
        lines.add("    vec4 inBeam = frame.beam * vec4(from + normalize(" + faces + ") * frame.eased.x, 1.0);");
        lines.add("    float " + lighting().sunlit() + " = texture(" + DEPTHS
                + ", vec3(inBeam.xy * 0.5 + 0.5, clamp(inBeam.z + frame.eased.y, 0.0, 1.0)));");
        lines.addAll(rayed());
        lines.add("    float " + lighting().met() + " = 0.0;");
        lines.add("    vec3 " + lighting().shows() + " = vec3(0.0);");
        lines.addAll(mirrored());
        // laid over what is already drawn as far as it hides it: wholly, unless its surface is seen through
        final String hidden = mixed() ? "clamp(" + writing.named(hides()) + ", 0.0, 1.0)" : "1.0";
        writing.lines().forEach(line -> lines.add("    " + line));
        // held to what a screen shows, unless brightness is true: then lit truly, and held only to what a wide picture
        // keeps
        lines.add("    shown = vec4(clamp(" + lit + ", 0.0, 1.0), " + hidden + ");");
        lines.addAll(widely(brightly, truly, lamply, lamped));
        lines.add("}");
        return new Shader(Stage.FRAGMENT, wearable(String.join("\n", lines) + "\n"));
    }

    /** {@code code}, refused where it reads a picture and the look's layouts bind it none. */
    String wearable(final String code) {
        if (!laid.pictures() && code.contains(new Worn().picturesName() + "[")) {
            throw new IllegalStateException("the surface reads pictures, and the look is laid out to read none:"
                    + " lay it out picturing");
        }
        return code;
    }

    /** What the fragment shader begins with: what it is handed and told, and all that is bound for it to read. */
    List<String> declared() {
        final List<String> lines = new ArrayList<>(List.of(laid.rays() ? RAYED : VERSION));
        if (laid.pictures()) {
            lines.add(LISTED);
        }
        lines.addAll(new Declared(laid.passed()).handedIn());
        if (laid.pictures()) {
            lines.add(worn("in"));
        }
        lines.addAll(new Declared(laid.frame()).block(laid.frameBound(), FRAME));
        lines.addAll(new Declared(laid.heeded()).pushed(DRAW));
        lines.add("layout(set = 0, binding = " + laid.depthsBound() + ") uniform sampler2DShadow " + DEPTHS + ";");
        if (laid.rays()) {
            lines.add("layout(set = 0, binding = " + laid.standingBound() + ") uniform accelerationStructureEXT "
                    + STANDING + ";");
        }
        if (laid.rays() && surface.mirrors()) {
            lines.add("layout(std430, set = 0, binding = " + laid.answersBound() + ") readonly buffer Answers {"
                    + " uvec2 " + ANSWERS + "[]; };");
        }
        lines.add("layout(std430, set = 0, binding = " + laid.lampsBound() + ") readonly buffer Lamps { vec4 "
                + Lamplit.LAMPS + "[]; };");
        if (laid.pictures()) {
            lines.add("layout(set = " + laid.picturesSet() + ", binding = " + laid.picturesBound()
                    + ") uniform sampler2DArray " + new Worn().picturesName() + "[];");
        }
        return lines;
    }

    /**
     * The fragment shader's lines for a look built to draw on wide colours: lit truly, as {@code brightly} writes it
     * into {@code truly}; and, built to be lit by lights besides, with what they give added, as {@code lamply} writes
     * it into {@code lamped}, once the lights near have been asked.
     */
    private List<String> widely(final Writing brightly, final String truly, final Writing lamply,
                                final String lamped) {
        final List<String> lines = new ArrayList<>(List.of("    if (WIDE) {"));
        brightly.lines().forEach(line -> lines.add("        " + line));
        lines.add("        shown.rgb = clamp(" + truly + ", 0.0, 65504.0);");
        lines.add("        if (LAMPS) {");
        new Lamplit(laid, surface.tightness(), lighting(), lighting().faces(surface)).lines()
                .forEach(line -> lines.add("            " + line));
        lamply.lines().forEach(line -> lines.add("            " + line));
        lines.add("            shown.rgb = clamp(" + truly + " + " + lamped + ", 0.0, 65504.0);");
        lines.add("        }");
        lines.add("    }");
        return lines;
    }

    /**
     * The fragment shader's lines for a frame whose shadows are found by rays, where the look asks any: a frame
     * that says how far a ray reaches has the point's share of the sun found by one, sent from the point, eased a
     * little the way its surface faces, toward the sun. Anything standing along it within reach leaves the point
     * in shadow. A frame that says no reach leaves what the sun's picture said.
     */
    private List<String> rayed() {
        if (!laid.rays()) {
            return List.of();
        }
        final String sunlit = lighting().sunlit();
        return List.of(
                "    if (frame.rays.y > 0.0) {",
                "        rayQueryEXT asked;",
                "        rayQueryInitializeEXT(asked, " + STANDING + ", gl_RayFlagsTerminateOnFirstHitEXT"
                        + " | gl_RayFlagsOpaqueEXT, 0xFF, from + normalize(" + lighting().faces(surface)
                        + ") * frame.rays.x, 0.0,"
                        + " -normalize(frame.sunTowards), frame.rays.y);",
                "        while (rayQueryProceedEXT(asked)) {",
                "        }",
                "        " + sunlit + " = rayQueryGetIntersectionTypeEXT(asked, true)"
                        + " == gl_RayQueryCommittedIntersectionNoneEXT ? 1.0 : 0.0;",
                "    }");
    }

    /**
     * The fragment shader's lines for what a mirror at the point shows, where the look asks rays and its surface
     * mirrors anything: in a frame that says how far a ray reaches and that mirrors show what stands, a ray is
     * sent from the point the way a mirror there sends the eye. What it meets first answers with its own colour
     * from afar, read from the table of what each group of what stands answers, at the group it met; a second ray
     * from there toward the sun says whether the sun reaches it; and so the mirror shows that colour in the ambient
     * light and, where the sun reaches, the sun's as it falls on the triangle met, whose corners the ray reads; and
     * what it gives of its own, its glow from afar, kept beside its colour, is added to that lit by nothing, as bright
     * by night as by day; where brightness is true, as many times as bright as the eight bits over its three
     * colours say, each a sixteenth of a doubling. Meeting nothing, the mirror shows the sky or the ground as it did.
     */
    private List<String> mirrored() {
        if (!laid.rays() || !surface.mirrors()) {
            return List.of();
        }
        final String none = "gl_RayQueryCommittedIntersectionNoneEXT";
        return List.of(
                "    if (frame.rays.y > 0.0 && frame.mirrors > 0.0) {",
                "        vec3 outward = normalize(" + lighting().faces(surface) + ");",
                "        outward = dot(outward, from) > 0.0 ? -outward : outward;",
                "        vec3 sent = reflect(normalize(from), outward);",
                "        vec3 leaving = from + outward * frame.rays.x;",
                "        rayQueryEXT mirror;",
                "        rayQueryInitializeEXT(mirror, " + STANDING + ", gl_RayFlagsOpaqueEXT, 0xFF, leaving, 0.0,"
                        + " sent, " + reaches() + ");",
                "        while (rayQueryProceedEXT(mirror)) {",
                "        }",
                "        if (rayQueryGetIntersectionTypeEXT(mirror, true) != " + none + ") {",
                "            uvec2 answered = " + ANSWERS + "[uint(rayQueryGetIntersectionInstanceCustomIndexEXT("
                        + "mirror, true)) + uint(rayQueryGetIntersectionGeometryIndexEXT(mirror, true))];",
                "            uint told = answered.x;",
                "            uint glows = answered.y;",
                "            float far = rayQueryGetIntersectionTEXT(mirror, true);",
                "            vec3 there = leaving + sent * (far - max(frame.rays.x, far * 0.002));",
                "            vec3 corners[3];",
                "            rayQueryGetIntersectionTriangleVertexPositionsEXT(mirror, true, corners);",
                "            vec3 turned = normalize(mat3(rayQueryGetIntersectionObjectToWorldEXT(mirror, true))"
                        + " * cross(corners[1] - corners[0], corners[2] - corners[0]));",
                "            turned = dot(turned, sent) > 0.0 ? -turned : turned;",
                "            float falls = max(dot(turned, -normalize(frame.sunTowards)), 0.0);",
                "            rayQueryEXT sunned;",
                "            rayQueryInitializeEXT(sunned, " + STANDING + ", gl_RayFlagsTerminateOnFirstHitEXT"
                        + " | gl_RayFlagsOpaqueEXT, 0xFF, there, 0.0, -normalize(frame.sunTowards), frame.rays.y);",
                "            while (rayQueryProceedEXT(sunned)) {",
                "            }",
                "            float reached = rayQueryGetIntersectionTypeEXT(sunned, true) == " + none
                        + " ? falls : 0.0;",
                "            " + lighting().shows() + " = vec3((told >> 16) & 255u, (told >> 8) & 255u, told & 255u)"
                        + " / 255.0 * (frame.ambient + frame.sun * reached)",
                "                + vec3((glows >> 16) & 255u, (glows >> 8) & 255u, glows & 255u) / 255.0;",
                "            if (WIDE) {",
                "                vec3 metColour = vec3((told >> 16) & 255u, (told >> 8) & 255u, told & 255u) / 255.0;",
                "                vec3 metGlow = vec3((glows >> 16) & 255u, (glows >> 8) & 255u, glows & 255u) / 255.0;",
                "                " + lighting().shows() + " = " + decoded("metColour"),
                "                    * (frame.ambient + frame.sun * reached) + " + decoded("metGlow")
                        + " * exp2(float(glows >> 24) / 16.0);",
                "            }",
                "            " + lighting().met() + " = 1.0;",
                "        }",
                "    }");
    }

    /**
     * How far the ray sent the mirror's way reaches: as far as the frame says. A surface that says for itself which
     * way it faces may send it down into the thing's own form, which is not where what it stands for lies: such a ray
     * reaches nothing, and the mirror shows the sky or the ground.
     */
    private String reaches() {
        return surface.faces().isEmpty() ? "frame.rays.y"
                : "dot(sent, faces) * dot(from, faces) < 0.0 ? frame.rays.y : 0.0";
    }

    /**
     * {@code colour}, a colour of three numbers as a screen shows it, written as the share of light it stands for:
     * through the inverse of the screen's own curve, as {@link com.example.fxsuite.vulkan.term.Colour#decoded}.
     */
    private String decoded(final String colour) {
        return "mix(" + colour + " / 12.92, pow((" + colour + " + 0.055) / 1.055, vec3(2.4)), step(vec3(0.04045), "
                + colour + "))";
    }

    /**
     * The look for where a pixel covers {@code covers} centimetres of the thing or more: the same, with whatever of
     * its surface can no longer be seen worked out once by {@code averaged} and left out of its shader.
     */
    public Look coarser(final double covers, final Averaged averaged) {
        return new Look(laid, surface.coarser(covers, averaged));
    }
}
