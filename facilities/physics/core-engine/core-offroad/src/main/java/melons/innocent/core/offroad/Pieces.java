package melons.innocent.core.offroad;

import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Standing;

import java.util.List;

/**
 * The pieces of solids that may be met: most of them bulge, so one look at one tells whether all of a lot of bodywork
 * is before a plane that all of the piece is behind.
 *
 * @param all the pieces, where they stand
 */
public record Pieces(List<Standing> all) {

    private static final double CM = 100;

    public Pieces {
        all = List.copyOf(all);
    }

    /** Those of them that may be within {@code more} metres of any of {@code lot}. */
    Pieces near(final Lot lot, final double more) {
        return new Pieces(all.stream().filter(piece -> !clear(piece, lot, more)).toList());
    }

    private boolean clear(final Standing piece, final Lot lot, final double more) {
        final Form.Off off = piece.off(lot.middle().times(CM));
        final double far = off.far() / CM - more;
        return far > lot.reach() || far > 0 && piece.form().bulges() && far > lot.toward(off.out());
    }

    boolean none() {
        return all.isEmpty();
    }
}
