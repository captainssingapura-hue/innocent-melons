package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Area;
import melons.innocent.grounds.core.Relief;

import java.util.List;

/**
 * Proposes a formation for something on a land, to be written down: its side just as far out as it needs to go to meet
 * the land all round, and its earth as deep as it needs to be. It is a proposal; the specification is what is written,
 * and nobody asks this again.
 *
 * @param of    what it is to be under, by name
 * @param under the underside of that, in centimetres and over the sea
 * @param land  the land as it lies
 * @param datum how high over the sea the land's height of nothing is, in centimetres
 */
public record ProposedFormation(String of, Area under, Relief land, double datum) {

    private static final double METRE = 100;
    /** How steep its side is, gentle before steep: where it is dug in, and where it is banked up. */
    private static final List<Tried.Lean> DUG = List.of(new Tried.Lean(1, 20), new Tried.Lean(4, 20));
    private static final List<Tried.Lean> BANKED = List.of(new Tried.Lean(0.667, 20), new Tried.Lean(4, 20));
    /** How far past the land its side goes, so that it surely meets it, in centimetres. */
    private static final double PAST = 30;
    private static final double STEP = 0.5;

    public Formation found() {
        final Sides.Side any = new Sides.Side(1, 1);
        final Area surface = new AreaBed(work(any, any, 1), under).surface();
        double high = 0;
        for (final Spot corner : surface.round()) {
            high = Math.max(high, new Rim(land, datum).over(corner));
        }
        return work(side(surface, DUG, 1), side(surface, BANKED, -1), Math.ceil(high / METRE) + 1);
    }

    private Formation work(final Sides.Side dug, final Sides.Side banked, final double deep) {
        return new Formation(of + ": formation", of, dug, banked, deep);
    }

    private Sides.Side side(final Area surface, final List<Tried.Lean> leans, final int way) {
        for (final Tried.Lean lean : leans) {
            for (double out = STEP; out <= lean.furthest(); out += STEP) {
                final Sides.Side side = new Sides.Side(lean.steep(), out);
                final AreaBed bed = new AreaBed(work(side, side, 1), under);
                if (new Rim(land, datum).clear(surface.edge(way > 0 ? bed.dug() : bed.banked()), way) >= PAST) {
                    return side;
                }
            }
        }
        throw new IllegalStateException("however steep, the side of what " + of + " lies on does not meet the land");
    }
}
