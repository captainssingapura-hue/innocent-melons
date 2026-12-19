package melons.innocent.signs.lettering;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The glyphs of a typeface, each worked out the first time it is asked for and kept: its outline traced and its face
 * cut into triangles. One is made for as long as lettering is being made, so a character written on many signs is
 * worked out once. Fonts are only read, never shown: Java is told it has no screen before any is asked for, unless it
 * was told otherwise.
 */
public final class Glyphs {

    /** How far a straight piece of an outline may stray from its curve, in a font's units. */
    private static final double FLATNESS = 0.12;

    private final Typeface typeface;
    private final Map<Integer, Glyph> kept = new HashMap<>();
    private final Map<String, Font> fonts = new HashMap<>();

    public Glyphs(final Typeface typeface) {
        if (System.getProperty("java.awt.headless") == null) {
            System.setProperty("java.awt.headless", "true");
        }
        this.typeface = typeface;
    }

    /** The usual typeface's. */
    public Glyphs() {
        this(new Typeface());
    }

    /** The glyph of {@code code}, worked out the first time. */
    public synchronized Glyph of(final int code) {
        return kept.computeIfAbsent(code, this::made);
    }

    private Glyph made(final int code) {
        final Font picked = typeface.font(code);
        final Font font = fonts.computeIfAbsent(picked.getFamily(Locale.ENGLISH), family -> picked);
        final GlyphVector vector = font.createGlyphVector(new FontRenderContext(null, true, true),
                new String(Character.toChars(code)));
        final double advance = vector.getGlyphMetrics(0).getAdvance();
        if (Character.isWhitespace(code)) {
            return new Glyph(code, font.getFamily(Locale.ENGLISH), List.of(), List.of(),
                    advance);
        }
        final List<Ring> rings = new Traced(FLATNESS).rings(vector.getOutline());
        return new Glyph(code, font.getFamily(Locale.ENGLISH), rings, new Trapezoids().of(rings), advance);
    }
}
