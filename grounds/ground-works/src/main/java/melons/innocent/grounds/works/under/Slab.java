package melons.innocent.grounds.works.under;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * Something long and as thick everywhere, such as a pavement, a kerb or a deck.
 *
 * @param top   its top
 * @param thick how thick it is, in centimetres
 */
public record Slab(Strip top, double thick) {

    /** It as solid pieces, those of each piece of its top together. */
    public List<List<Cast>> casts() {
        final List<Flat> flats = top.flats();
        final List<List<Cast>> casts = new ArrayList<>();
        for (int k = 0; k < flats.size(); k += 2) {
            casts.add(List.of(new Cast(flats.get(k), thick), new Cast(flats.get(k + 1), thick)));
        }
        return casts;
    }

    public Sheet over(final Cover cover) {
        return new Sheets().of(top.flats(), cover);
    }

    /** Its underside. */
    public Sheet under(final Cover cover) {
        final List<Patch> patches = new ArrayList<>();
        top.raised(-thick).flats().forEach(flat -> patches.addAll(new Sheets().patches(flat.corners(), flat.plane()
                .facing().times(-1))));
        return new Sheet(patches, cover);
    }

    /** Its sides all round, straight down: along its left edge and back along its right. */
    public Sheet sides(final Cover cover) {
        final List<Spot> round = top.round();
        final Spot down = new Spot(0, -thick, 0);
        final List<Patch> patches = new ArrayList<>();
        for (int corner = 0; corner < round.size(); corner++) {
            final Spot one = round.get(corner);
            final Spot other = round.get((corner + 1) % round.size());
            // going on along the left edge, out of it is on the left hand
            final Spot out = new Spot(one.along() - other.along(), 0, other.across() - one.across()).unit();
            patches.addAll(new Sheets().patches(List.of(one, other, other.plus(down), one.plus(down)), out));
        }
        return new Sheet(patches, cover);
    }
}
