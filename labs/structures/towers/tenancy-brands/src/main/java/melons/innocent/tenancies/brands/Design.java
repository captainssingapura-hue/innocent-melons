package melons.innocent.tenancies.brands;

import melons.innocent.shophouses.core.Signs;
import melons.innocent.tenancies.core.Colour;
import melons.innocent.tenancies.core.Emblem;
import melons.innocent.tenancies.core.Projecting;
import melons.innocent.tenancies.core.Sign;
import melons.innocent.tenancies.core.Signage;
import melons.innocent.tenancies.core.Wording;

import java.util.Locale;

/**
 * How a brand's signage is designed, said flat so any part of it may be told otherwise: its style, its wording, the
 * colour of its face (a lit box's, or a plain board's), of its main line and of its second, and of what is behind
 * (a lit box's returns, or the fascia letters stand off); a projecting disc's letters, nothing where it has none,
 * with the disc's colour and its letters'; and its emblem, an emoji or nothing, and the one colour it is drawn in.
 *
 * @param style       the style of its main sign
 * @param wording     what it says
 * @param face        the colour of a lit box's face, or a board's
 * @param letters     the colour of its main line
 * @param second      the colour of its second line
 * @param back        the colour of a lit box's returns, or of the fascia letters stand off
 * @param disc        a projecting disc's letters, or nothing for none
 * @param discFace    the disc's colour
 * @param discLetters its letters' colour
 * @param emblem      its emblem, an emoji, or nothing for none
 */
public record Design(Style style, Wording wording, Colour face, Colour letters, Colour second, Colour back,
                     String disc, Colour discFace, Colour discLetters, Emblem emblem) {

    /** With no emblem. */
    public Design(final Style style, final Wording wording, final Colour face, final Colour letters,
                  final Colour second, final Colour back, final String disc, final Colour discFace,
                  final Colour discLetters) {
        this(style, wording, face, letters, second, back, disc, discFace, discLetters, new Emblem());
    }

    /** The signage it is. */
    public Signage signage() {
        final Projecting projecting = disc.isBlank() ? new Projecting.None()
                : new Projecting.Disc(disc, discFace, discLetters);
        final Sign sign = switch (style) {
            case PLAIN -> new Sign.Plain(new Signs.Board(wording.main().toUpperCase(Locale.ROOT), face.red(),
                    face.green(), face.blue()));
            case LIT_BOX -> new Sign.LitBox(wording, face, letters, second, back);
            case STAND_OFF -> new Sign.StandOff(wording, letters, second, back, false);
            case SLATTED -> new Sign.StandOff(wording, letters, second, back, true);
        };
        return new Signage(sign, projecting, emblem);
    }

    /** The same with another style. */
    public Design styled(final Style other) {
        return new Design(other, wording, face, letters, second, back, disc, discFace, discLetters, emblem);
    }

    /** The same saying {@code other}. */
    public Design worded(final Wording other) {
        return new Design(style, other, face, letters, second, back, disc, discFace, discLetters, emblem);
    }

    /** The same with its colours {@code face}, {@code letters}, {@code second} and {@code back}. */
    public Design coloured(final Colour newFace, final Colour newLetters, final Colour newSecond,
                           final Colour newBack) {
        return new Design(style, wording, newFace, newLetters, newSecond, newBack, disc, discFace, discLetters,
                emblem);
    }

    /** The same with a projecting disc of {@code letters}, nothing for none, in {@code face} and {@code colour}. */
    public Design disced(final String newLetters, final Colour newFace, final Colour colour) {
        return new Design(style, wording, face, letters, second, back, newLetters, newFace, colour, emblem);
    }

    /** The same with {@code other} for its emblem. */
    public Design marked(final Emblem other) {
        return new Design(style, wording, face, letters, second, back, disc, discFace, discLetters, other);
    }
}
