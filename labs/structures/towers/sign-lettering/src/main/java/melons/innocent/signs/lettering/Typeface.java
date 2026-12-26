package melons.innocent.signs.lettering;

import java.awt.Font;
import java.util.List;
import java.util.Locale;

/**
 * Which fonts lettering is taken from, in the order they are tried, all bold: for each character the first that is
 * installed on the machine and has it. Nothing is shipped; the last is Java's own logical sans serif, which is always
 * there. The usual list is bold Latin of either case first (a rounded face, then Arial, then Segoe UI), and Chinese
 * after (Microsoft YaHei, SimHei, Noto Sans CJK SC), so Latin is drawn in a Latin face and Chinese in a Chinese one.
 *
 * @param families the fonts' family names, in the order they are tried
 */
public record Typeface(List<String> families) {

    /** The logical font Java always has, tried last of all. */
    private static final String LAST = "SansSerif";
    /** How large a font is asked for: the units a glyph is first said in. */
    static final int UNITS = 100;

    public Typeface {
        families = List.copyOf(families);
    }

    /** The usual list. */
    public Typeface() {
        this(List.of("Arial Rounded MT Bold", "Arial", "Segoe UI", "Microsoft YaHei", "SimHei", "Noto Sans CJK SC",
                "Noto Sans SC"));
    }

    /** The font that draws {@code code}: the first of the list installed and having it, else the logical one. */
    Font font(final int code) {
        for (final String family : families) {
            final Font font = new Font(family, Font.BOLD, UNITS);
            if (font.getFamily(Locale.ENGLISH).equalsIgnoreCase(family) && font.canDisplay(code)) {
                return font;
            }
        }
        return new Font(LAST, Font.BOLD, UNITS);
    }

    /** Which of the list is installed on this machine, in order. */
    public List<String> installed() {
        return families.stream().filter(family -> new Font(family, Font.BOLD, UNITS).getFamily(Locale.ENGLISH)
                .equalsIgnoreCase(family)).toList();
    }

    /** Whether some font of the list, not counting the logical one, has every character of {@code text}. */
    public boolean draws(final String text) {
        return text.codePoints().allMatch(code -> Character.isWhitespace(code) || families.stream().anyMatch(
                family -> {
                    final Font font = new Font(family, Font.BOLD, UNITS);
                    return font.getFamily(Locale.ENGLISH).equalsIgnoreCase(family) && font.canDisplay(code);
                }));
    }
}
