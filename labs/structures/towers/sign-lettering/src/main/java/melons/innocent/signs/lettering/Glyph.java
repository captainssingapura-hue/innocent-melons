package melons.innocent.signs.lettering;

import java.util.List;

/**
 * One character as a font draws it, in the font's own units, its baseline at nothing and its start at nothing: its
 * outline as rings, its face as triangles, how far on the next character begins, and which font it was taken from.
 *
 * @param code      the character
 * @param family    the font it was taken from
 * @param rings     its outline, each ring gone round with the letter on its left
 * @param triangles its face
 * @param advance   how far on the next begins
 */
public record Glyph(int code, String family, List<Ring> rings, List<Triangle> triangles, double advance) {

    public Glyph {
        rings = List.copyOf(rings);
        triangles = List.copyOf(triangles);
    }
}
