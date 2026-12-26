package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.term.Surface;

import java.util.List;

/**
 * What a look's fragment shader asks by rays, where it asks any: whether the sun reaches the point, and what a mirror
 * at the point shows of what stands. The lines of the shader that ask it, and nothing more.
 */
record Rayed(Laid laid, Surface surface, Lit lighting) {

    static final String STANDING = "standing";
    static final String ANSWERS = "answers";
    /** Whether anything of a card is at the pixel, for a look that says first whether there is. */
    static final String THERE = "there";

    /** Asked only where something of the thing is, for a card with something pictured on it. */
    private String asked() {
        return surface.only().isPresent() || laid.turns() && surface.veils().isPresent() ? " && " + THERE : "";
    }

    /**
     * How far from a point its shadow is asked for: at the point; or, for a card, which is not where what it stands for
     * is, as far toward the sun as that reaches, so that what stands there by itself to cast its shadow is not taken to
     * stand in its own light.
     */
    String clear() {
        return laid.turns() ? " - normalize(frame.sunTowards) * turned.z" : "";
    }

    /**
     * The fragment shader's lines for a frame whose shadows are found by rays, where the look asks any: a frame
     * that says how far a ray reaches has the point's share of the sun found by one, sent from the point, eased a
     * little the way its surface faces, toward the sun. Anything standing along it within reach leaves the point
     * in shadow. A frame that says no reach leaves what the sun's picture said.
     */
    List<String> rayed() {
        if (!laid.rays()) {
            return List.of();
        }
        final String sunlit = lighting.sunlit();
        return List.of(
                "    if (frame.rays.y > 0.0" + asked() + ") {",
                "        rayQueryEXT asked;",
                "        rayQueryInitializeEXT(asked, " + STANDING + ", gl_RayFlagsTerminateOnFirstHitEXT"
                        + " | gl_RayFlagsOpaqueEXT, 0xFF, from" + clear() + " + normalize(" + lighting.faces(surface)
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
    List<String> mirrored() {
        if (!laid.rays() || !surface.mirrors()) {
            return List.of();
        }
        final String none = "gl_RayQueryCommittedIntersectionNoneEXT";
        return List.of(
                "    if (frame.rays.y > 0.0 && frame.mirrors > 0.0" + asked() + ") {",
                "        vec3 outward = normalize(" + lighting.faces(surface) + ");",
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
                "            " + lighting.shows() + " = vec3((told >> 16) & 255u, (told >> 8) & 255u, told & 255u)"
                        + " / 255.0 * (frame.ambient + frame.sun * reached)",
                "                + vec3((glows >> 16) & 255u, (glows >> 8) & 255u, glows & 255u) / 255.0;",
                "            if (WIDE) {",
                "                vec3 metColour = vec3((told >> 16) & 255u, (told >> 8) & 255u, told & 255u) / 255.0;",
                "                vec3 metGlow = vec3((glows >> 16) & 255u, (glows >> 8) & 255u, glows & 255u) / 255.0;",
                "                " + lighting.shows() + " = " + decoded("metColour"),
                "                    * (frame.ambient + frame.sun * reached) + " + decoded("metGlow")
                        + " * exp2(float(glows >> 24) / 16.0);",
                "            }",
                "            " + lighting.met() + " = 1.0;",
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
}
