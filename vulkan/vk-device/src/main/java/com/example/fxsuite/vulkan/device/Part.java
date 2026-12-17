package com.example.fxsuite.vulkan.device;

/**
 * A part of a mesh, to be drawn by itself: so many of its corners, three to a triangle, one after another in the order
 * the mesh has them. So what is made of several materials is one mesh on the card, and each material a draw of a part.
 *
 * @param from which corner is its first, the mesh's own first being nothing
 * @param many how many corners it has
 */
public record Part(int from, int many) {

    private static final int CORNERS = 3;

    public Part {
        if (from < 0 || many <= 0 || from % CORNERS != 0 || many % CORNERS != 0) {
            throw new IllegalArgumentException("a part is whole triangles, at least one: " + many + " corners from "
                    + from);
        }
    }
}
