package com.example.fxsuite.vulkan.shade;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A thing drawn as where it is and nothing more: the one shader that places each point of a mesh, with none to
 * colour it. What draws the sun's own picture of a frame, which keeps only how near each thing is; every mesh is
 * drawn into it by this, whatever it looks like, since it is laid out and told as every look is; but for a look whose
 * points slide, which has one of its own, sliding them by the same rule.
 */
public record Outlined(Laid laid, Optional<Sliding> slides) {

    private static final String VERSION = "#version 450";
    private static final String FRAME = "frame";
    private static final String DRAW = "draw";

    /** For things whose points are where their meshes have them. */
    public Outlined(final Laid laid) {
        this(laid, Optional.empty());
    }

    public Outlined {
        // asked now: the shader's own line names these, so a layout without one is refused here
        laid.placing().forEach(laid.point()::field);
        laid.frame().field("seen");
        laid.draw().field("placed");
        laid.copy().field("copied");
    }

    /** The shader run for each point of the mesh. */
    public Shader vertex() {
        final List<String> lines = new ArrayList<>(List.of(VERSION));
        lines.addAll(new Declared(laid.point()).taken(laid.placing()));
        lines.addAll(new Declared(laid.picturing(false).heededCopy()).takenFrom(laid.copyPlace()));
        lines.addAll(new Declared(laid.frame()).block(laid.frameBound(), FRAME));
        lines.addAll(new Declared(laid.picturing(false).heeded()).pushed(DRAW));
        lines.add("void main() {");
        lines.addAll(new Moved(slides).lines());
        lines.add("    gl_Position = frame.seen * (draw.placed * (copied * vec4(" + new Moved(slides).point()
                + ", 1.0)));");
        lines.add("}");
        return new Shader(Stage.VERTEX, String.join("\n", lines) + "\n");
    }
}
