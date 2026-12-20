package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.layout.Layout;

import java.util.ArrayList;
import java.util.List;

/**
 * A look that covers a whole picture and reads others, described once: how many pictures it reads, and what it is
 * told each time it is drawn ({@code told}). It draws no mesh, but one triangle large enough to cover the picture
 * drawn on, every pixel of it handed where it lies across and down the picture, from nothing at the top left corner
 * to one at the bottom right ({@code along}); the pictures it reads are read there. Its vertex shader is written
 * here, and the declarations its fragment shader begins with, so whoever writes the rest writes only what is done
 * at each pixel: the pictures are {@code picture0}, {@code picture1} and so on, what it is told is reached through
 * {@code told}, and what it gives is {@code shown}.
 */
public record Covered(Layout told, int pictures) {

    private static final String VERSION = "#version 450";

    public Covered {
        if (pictures < 1) {
            throw new IllegalArgumentException("a look that covers a picture reads one picture or more, not "
                    + pictures);
        }
    }

    /** Which picture it reads as {@code picture} is, as its shader declares it: so many from nothing. */
    public String picture(final int which) {
        if (which < 0 || which >= pictures) {
            throw new IllegalArgumentException("it reads " + pictures + " pictures, and no picture " + which);
        }
        return "picture" + which;
    }

    /**
     * Its vertex shader: three corners, worked out from which corner each is, making one triangle twice as wide and
     * twice as tall as the picture, whose corner is the picture's top left corner, so it covers all of it.
     */
    public Shader vertex() {
        return new Shader(Stage.VERTEX, String.join("\n", List.of(VERSION,
                "layout(location = 0) out vec2 along;",
                "void main() {",
                "    along = vec2((gl_VertexIndex << 1) & 2, gl_VertexIndex & 2);",
                "    gl_Position = vec4(along * 2.0 - 1.0, 0.0, 1.0);",
                "}")) + "\n");
    }

    /** What its fragment shader begins with: where the pixel lies, the pictures, what it is told, what it gives. */
    public List<String> declared() {
        final List<String> lines = new ArrayList<>(List.of(VERSION, "layout(location = 0) in vec2 along;"));
        for (int which = 0; which < pictures; which++) {
            lines.add("layout(set = 0, binding = " + which + ") uniform sampler2D " + picture(which) + ";");
        }
        lines.addAll(new Declared(told).pushed("told"));
        lines.add("layout(location = 0) out vec4 shown;");
        return lines;
    }

    /** Its fragment shader: what {@link #declared} begins it with, then {@code body}, the lines of {@code main}. */
    public Shader fragment(final List<String> body) {
        final List<String> lines = new ArrayList<>(declared());
        lines.add("void main() {");
        body.forEach(line -> lines.add("    " + line));
        lines.add("}");
        return new Shader(Stage.FRAGMENT, String.join("\n", lines) + "\n");
    }
}
