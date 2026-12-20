package melons.innocent.grounds.roads;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.earth.Sheets;

import java.util.ArrayList;
import java.util.List;

/**
 * Something long and as thick everywhere, such as a pavement or a kerb.
 *
 * @param top   its top
 * @param thick how thick it is, in centimetres
 */
record Slab(Strip top, double thick) {

    /** It as solid pieces, those of each piece of its top together. */
    List<List<Cast>> casts() {
        final List<Flat> flats = top.flats();
        final List<List<Cast>> casts = new ArrayList<>();
        for (int k = 0; k < flats.size(); k += 2) {
            casts.add(List.of(new Cast(flats.get(k), thick), new Cast(flats.get(k + 1), thick)));
        }
        return casts;
    }

    Sheet over(final Cover cover) {
        return new Sheets().of(top.flats(), cover);
    }

    /** Its sides all round, straight down: along its left edge and back along its right. */
    Sheet sides(final Cover cover) {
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
