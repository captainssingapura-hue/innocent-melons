package melons.innocent.grounds.works;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Above;
import melons.innocent.grounds.core.Clip;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Plane;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.under.Sheets;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.ToDoubleFunction;

/**
 * What others dig bare of the earth of a groundwork. Each groundwork is worked out on the land as nature left it, and of
 * its earth only what is over that is seen: it knows of no other. Where another has dug that land away the earth in it
 * comes out, and is seen as well; and only once all of them are known is it known where.
 *
 * @param land      the land with all that is dug in it, by whichever of them
 * @param stretches the groundworks, each with its own
 */
record Bared(Relief land, List<Stretch> stretches) {

    /** How far over what is dug earth is to be, to be bared by it: two may be dug to one level. */
    private static final double OVER = 0.1;

    /** All of them, each seen as it is on the land as they leave it. */
    List<Stretch> all() {
        return stretches.parallelStream().map(this::seen).toList();
    }

    private Stretch seen(final Stretch one) {
        final List<Flat> bared = bared(one);
        if (bared.isEmpty()) {
            return one;
        }
        final Stretch.Body body = one.banked();
        final List<Sheet> sheets = new ArrayList<>(body.faces().sheets());
        final Cover earth = sheets.getFirst().cover();
        sheets.add(new Sheets().of(bared.stream().map(flat -> flat.from(body.at())).toList(), earth));
        return new Stretch(one.name(), one.dug(), new Stretch.Body(body.at(), body.solid(), new Faces(body.faces()
                .panels(), sheets)), one.laid(), one.earth(), one.takes());
    }

    /** What others have dug bare of its earth, in the land's frame. */
    private List<Flat> bared(final Stretch one) {
        if (one.earth().isEmpty()) {
            return List.of();
        }
        final Set<Dug> own = new HashSet<>(one.dug());
        final List<Dug> others = land.near(one.earth().stream().map(Flat::round).reduce(Bounds::and).orElseThrow())
                .pads().stream().filter(dug -> !own.contains(dug)).toList();
        final List<Flat> bared = new ArrayList<>();
        for (final Flat top : one.earth()) {
            final Bounds round = top.round();
            List<Flat> left = List.of(top);
            for (final Dug dug : others) {
                if (dug.over(round)) {
                    for (final Flat floor : dug.flats()) {
                        left = beside(floor.round(), round) ? left : parted(left, floor, bared);
                    }
                }
            }
        }
        // what is over the land as nature left it is seen already
        return new Above(land).under(bared);
    }

    /** Whether a floor is beside something, or all of it over that. */
    private boolean beside(final Bounds floor, final Bounds top) {
        return floor.least().across() > top.most().across() || floor.most().across() < top.least().across() || floor
                .least().along() > top.most().along() || floor.most().along() < top.least().along() || floor.least()
                        .up() > top.most().up();
    }

    /** What of {@code tops} is not over {@code floor}; what is, is put to {@code bared}. */
    private List<Flat> parted(final List<Flat> tops, final Flat floor, final List<Flat> bared) {
        final Clip clip = new Clip();
        final Plane plane = floor.plane();
        final List<ToDoubleFunction<Spot>> sides = new ArrayList<>();
        for (int corner = 0; corner < floor.corners().size(); corner++) {
            final int side = corner;
            sides.add(spot -> floor.within(side, spot.across(), spot.along()));
        }
        sides.add(spot -> spot.up() - OVER - plane.high(spot.across(), spot.along()));
        final List<Flat> left = new ArrayList<>();
        for (final Flat top : tops) {
            final List<Flat> rest = new ArrayList<>();
            List<Spot> over = top.corners();
            for (final ToDoubleFunction<Spot> side : sides) {
                final List<Spot> beyond = clip.part(over, spot -> -side.applyAsDouble(spot));
                if (clip.any(beyond)) {
                    rest.add(new Flat(beyond));
                }
                over = clip.part(over, side);
                if (!clip.any(over)) {
                    break;
                }
            }
            if (clip.any(over)) {
                bared.add(new Flat(over));
                left.addAll(rest);
            } else {
                left.add(top);
            }
        }
        return left;
    }
}
