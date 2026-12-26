package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * The plates in a cell's corners, from where its bars run: round the door's opening, and in the frame the two lock
 * posts make with the floor and the roof.
 *
 * @param cell  the cell
 * @param side  its side frame's bars
 * @param floor its floor's
 */
record CellCorners(SafetyCell cell, SideBars side, FloorBars floor) {

    private static final double REACH = 12;
    private static final Place UP = new Place(0, 1, 0);
    private static final Place AHEAD = new Place(0, 0, 1);

    List<CellGusset> all() {
        final SideLines at = cell.side();
        final CellSections big = cell.sections();
        final CrossLines.Bowed arch = cell.across().arch();
        final double sill = big.sill().deep() / 2;
        final Place bow = new Place(arch.half() - at.head().across(), arch.by(), 0).unit();
        final double lock = at.lock();
        final String overLocks = CrossBars.bow(1);
        return List.of(
                in("hinge post foot gusset", SideBars.SILL, SideBars.HINGE, new Place(at.out(), sill, at.hinge()),
                        AHEAD.times(-1), sill, UP, big.hinge().deep() / 2),
                in("lock post foot gusset", SideBars.SILL, SideBars.LOCK, new Place(at.out(), sill, lock), AHEAD, sill,
                        UP, big.lock().deep() / 2),
                in("windscreen pillar head gusset", SideBars.RAIL, SideBars.PILLAR, at.head(), AHEAD.times(-1),
                        big.rail().deep() / 2, side.slant(), big.pillar().deep() / 2),
                in("lock post head gusset", SideBars.RAIL, SideBars.LOCK, side.top(lock), AHEAD, 0, side.lean(),
                        big.lock().deep() / 2),
                new CellGusset("lock post floor gusset", SideBars.LOCK, FloorBars.crossmember(1),
                        new Place(at.out() - big.lock().wide() / 2, floor.railTop() + big.across().deep(), lock), UP,
                        new Place(-1, 0, 0), REACH),
                bowed(overLocks, bow));
    }

    /** The one under the bow over the lock posts: where a post's inner face, carried on, meets the bow's underside. */
    private CellGusset bowed(final String overLocks, final Place bow) {
        final SideLines at = cell.side();
        final double railIn = at.head().across() - cell.sections().rail().wide() / 2;
        final double under = cell.across().arch().up() - cell.sections().bow().deep() / 2 / -bow.across();
        final double up = under - side.railUnder();
        final Place lean = side.lean();
        final Place face = new Place(at.head().across() - cell.sections().lock().wide() / 2 / -lean.up(),
                side.railUnder(), at.lock());
        final double over = Math.min(railIn, face.across());
        return new CellGusset("lock post roof gusset", SideBars.LOCK, overLocks,
                new Place(over, side.railUnder(), at.lock()).plus(lean.times(up / lean.up())), lean, bow, REACH);
    }

    /**
     * One in the angle of two bars whose middle lines run {@code one} and {@code other} from {@code meet}, their faces
     * {@code half} and {@code far} from those.
     */
    private CellGusset in(final String name, final String carrier, final String to, final Place meet, final Place one,
                          final double half, final Place other, final double far) {
        final double turn = Math.sqrt(1 - Math.pow(one.dot(other), 2));
        return new CellGusset(name, carrier, to, meet.plus(one.times(far / turn)).plus(other.times(half / turn)), one,
                other, REACH);
    }
}
