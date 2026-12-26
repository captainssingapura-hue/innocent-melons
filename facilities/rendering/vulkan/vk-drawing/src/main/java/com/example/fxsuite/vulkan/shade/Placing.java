package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.term.Worn;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The shader a look runs for each point of a mesh: it places the point as the camera sees it, slid by the look's own
 * rule where it has one, and hands on what the shader for each pixel reads.
 */
record Placing(Laid laid, Optional<Sliding> slides) {

    private static final String VERSION = "#version 450";
    private static final String FRAME = "frame";
    private static final String DRAW = "draw";

    /** The shader. */
    Shader vertex() {
        final List<String> lines = new ArrayList<>(List.of(VERSION));
        lines.addAll(new Declared(laid.point()).taken(laid.taking()));
        lines.addAll(new Declared(laid.heededCopy()).takenFrom(laid.copyPlace()));
        lines.addAll(new Declared(laid.frame()).block(laid.frameBound(), FRAME));
        lines.addAll(new Declared(laid.heeded()).pushed(DRAW));
        lines.addAll(new Declared(laid.passed()).handedOn());
        if (laid.pictures()) {
            lines.add(worn("out"));
        }
        lines.add("void main() {");
        lines.addAll(laid.turns() ? turned() : placed());
        if (laid.pictures()) {
            lines.add("    " + new Worn().wornName() + " = wears > 0.0 ? wears : draw.wears;");
        }
        lines.add("}");
        return new Shader(Stage.VERTEX, String.join("\n", lines) + "\n");
    }

    /** Each point where its mesh and its copy have it. */
    private List<String> placed() {
        final List<String> lines = new ArrayList<>(new Moved(slides).lines());
        lines.addAll(List.of(
                "    vec4 seenFrom = draw.placed * (copied * vec4(" + new Moved(slides).point() + ", 1.0));",
                "    at = on;",
                "    faces = mat3(draw.placed) * (mat3(copied) * facing);",
                "    from = seenFrom.xyz;",
                "    gl_Position = frame.seen * seenFrom;"));
        return lines;
    }

    /**
     * Each point of a card about its copy's own middle, the card square to the line from there to the eye and level
     * to its right; from right over it, its right is the world's. Where on the thing a point is said to be is where it
     * is from the middle in the thing's own frame, of how far it reaches; and the way it faces, the way to the eye.
     */
    private List<String> turned() {
        return List.of(
                "    vec3 middle = (draw.placed * (copied * vec4(0.0, 0.0, 0.0, 1.0))).xyz;",
                "    mat3 own = mat3(draw.placed) * mat3(copied);",
                "    float reaches = length(own[0]);",
                "    vec3 toEye = normalize(-middle);",
                "    vec3 aside = abs(toEye.y) < 0.99999 ? normalize(cross(toEye, vec3(0.0, 1.0, 0.0)))"
                        + " : vec3(1.0, 0.0, 0.0);",
                "    vec3 off = aside * point.x + cross(aside, toEye) * point.y;",
                "    at = transpose(own) * off / reaches;",
                "    faces = toEye;",
                "    from = middle + off * reaches;",
                "    turned = vec3(own[0].x / reaches, own[0].z / reaches, reaches);",
                "    gl_Position = frame.seen * vec4(from, 1.0);");
    }

    /** Which picture the thing wears, one for the whole of a triangle, handed {@code way} after all else handed on. */
    String worn(final String way) {
        return "layout(location = " + laid.passed().fields().size() + ") flat " + way + " float " + new Worn()
                .wornName() + ";";
    }
}
