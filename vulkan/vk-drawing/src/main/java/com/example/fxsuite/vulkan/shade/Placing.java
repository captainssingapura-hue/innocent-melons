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
        lines.addAll(new Declared(laid.point()).taken());
        lines.addAll(new Declared(laid.heededCopy()).takenFrom(laid.copyPlace()));
        lines.addAll(new Declared(laid.frame()).block(laid.frameBound(), FRAME));
        lines.addAll(new Declared(laid.heeded()).pushed(DRAW));
        lines.addAll(new Declared(laid.passed()).handedOn());
        if (laid.pictures()) {
            lines.add(worn("out"));
        }
        lines.add("void main() {");
        lines.addAll(new Moved(slides).lines());
        lines.addAll(List.of(
                "    vec4 seenFrom = draw.placed * (copied * vec4(" + new Moved(slides).point() + ", 1.0));",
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

    /** Which picture the thing wears, one for the whole of a triangle, handed {@code way} after all else handed on. */
    String worn(final String way) {
        return "layout(location = " + laid.passed().fields().size() + ") flat " + way + " float " + new Worn()
                .wornName() + ";";
    }
}
