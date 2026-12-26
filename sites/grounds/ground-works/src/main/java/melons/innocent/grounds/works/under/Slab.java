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
 * Something long, between a strip and another under it, such as a pavement, a kerb, a deck or a girder.
 *
 * @param top   its top
 * @param below its underside, told at the same places
 */
public record Slab(Strip top, Strip below) {

    /** One as thick everywhere, in centimetres. */
    public Slab(final Strip top, final double thick) {
        this(top, top.raised(-thick));
    }

    /** It as solid pieces, those of each piece of its top together. */
    public List<List<Cast>> casts() {
        final List<Flat> flats = top.flats();
        final List<Flat> feet = below.flats();
        final List<List<Cast>> casts = new ArrayList<>();
        for (int k = 0; k < flats.size(); k += 2) {
            casts.add(List.of(new Cast(flats.get(k), feet.get(k)), new Cast(flats.get(k + 1), feet.get(k + 1))));
        }
        return casts;
    }

    public Sheet over(final Cover cover) {
        return new Sheets().of(top.flats(), cover);
    }

    /** Its underside. */
    public Sheet under(final Cover cover) {
        final List<Patch> patches = new ArrayList<>();
        below.flats().forEach(flat -> patches.addAll(new Sheets().patches(flat.corners(), flat.plane()
                .facing().times(-1))));
        return new Sheet(patches, cover);
    }

    /** Its sides all round, straight down: along its left edge and back along its right. */
    public Sheet sides(final Cover cover) {
        final List<Spot> round = top.round();
        final List<Spot> under = below.round();
        final List<Patch> patches = new ArrayList<>();
        for (int corner = 0; corner < round.size(); corner++) {
            final Spot one = round.get(corner);
            final int next = (corner + 1) % round.size();
            final Spot other = round.get(next);
            // going on along the left edge, out of it is on the left hand
            final Spot out = new Spot(one.along() - other.along(), 0, other.across() - one.across()).unit();
            patches.addAll(new Sheets().patches(List.of(one, other, under.get(next), under.get(corner)), out));
        }
        return new Sheet(patches, cover);
    }
}
