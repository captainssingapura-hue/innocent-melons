package melons.innocent.tenancies.core;

import melons.innocent.signs.lettering.Fit;
import melons.innocent.signs.lettering.Glyphs;
import melons.innocent.signs.lettering.Letter;
import melons.innocent.signs.lettering.Typeface;
import melons.innocent.signs.lettering.Writing;

import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * An emblem as lettering: its emoji from Segoe UI Emoji where that is installed and has it, rounder and bolder and so
 * the better read on a sign, else from Segoe UI Symbol, else from any font installed that has it; in one colour, as
 * Java reads an emoji font's outline and not its colours. Nothing, where there is no emblem or no font has it.
 *
 * @param emblem the emblem
 */
record Emblems(Emblem emblem) {

    /** The emblem as letters, centred, no higher and no wider than {@code size} centimetres; nothing where none. */
    List<Letter> written(final double size) {
        if (!emblem.any()) {
            return List.of();
        }
        final Typeface usual = new Typeface(List.of("Segoe UI Emoji", "Segoe UI Symbol"));
        final Typeface face = usual.draws(emblem.glyph()) ? usual : new Typeface(Arrays.stream(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames(Locale.ENGLISH))
                .filter(family -> new Typeface(List.of(family)).draws(emblem.glyph())).limit(1).toList());
        if (face.families().isEmpty()) {
            return List.of();
        }
        return new Writing(new Glyphs(face)).written(emblem.glyph(), new Fit(size, size, true));
    }
}
