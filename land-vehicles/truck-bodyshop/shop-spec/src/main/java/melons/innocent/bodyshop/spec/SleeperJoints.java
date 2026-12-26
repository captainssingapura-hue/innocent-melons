package melons.innocent.bodyshop.spec;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the bars of the box behind a cab are joined, to the cab's and to one another; and the plates in its corners.
 *
 * @param bars the bars
 */
record SleeperJoints(SleeperBars bars) {

    private static final double REACH = 12;
    private static final Place UP = new Place(0, 1, 0);
    private static final Place AHEAD = new Place(0, 0, 1);

    List<CellJoint> all() {
        final List<CellJoint> all = new ArrayList<>(floor());
        all.addAll(sides());
        for (int k = 0; k < bars.bows().size(); k++) {
            final double along = bars.bows().get(k);
            all.add(new CellJoint(SleeperBars.SHOULDER, SleeperBars.bow(k), new Place(bars.roofIn(),
                    bars.on(along).up(), along)));
        }
        for (int k = 0; k < bars.lines().beams().size(); k++) {
            final double up = bars.lines().beams().get(k);
            all.add(new CellJoint(SleeperBars.CORNER, SleeperBars.beam(k), new Place(bars.postIn(up), up,
                    bars.back())));
        }
        return all;
    }

    private List<CellJoint> floor() {
        final SafetyCell cell = bars.cell();
        final double up = cell.under().crossUp();
        final double sill = cell.sections().sill().deep() / 2;
        final List<CellJoint> all = new ArrayList<>(List.of(
                new CellJoint(SideBars.SILL, SleeperBars.SILL, new Place(cell.side().sillOut(), sill, 0)),
                new CellJoint(FloorBars.RAIL, SleeperBars.RAIL, new Place(cell.floor().rail(),
                        cell.sections().floor().deep() / 2, 0))));
        final List<Double> across = new ArrayList<>(bars.lines().across());
        across.add(bars.back());
        for (int k = 0; k < across.size(); k++) {
            final String name = k == across.size() - 1 ? SleeperBars.BACK : SleeperBars.crossmember(k);
            all.add(new CellJoint(SleeperBars.SILL, name, new Place(cell.under().sillIn(), up, across.get(k))));
            all.add(new CellJoint(SleeperBars.RAIL, name, new Place(cell.floor().rail(), cell.under().railTop(),
                    across.get(k))));
        }
        return all;
    }

    private List<CellJoint> sides() {
        final SafetyCell cell = bars.cell();
        final SideLines at = cell.side();
        final double side = bars.lines().side();
        final double foot = cell.sides().sillTop();
        final double waist = bars.lines().waist();
        final double over = at.head().across();
        return List.of(
                new CellJoint(SleeperBars.SILL, SleeperBars.CORNER, new Place(at.out(), foot, bars.back())),
                new CellJoint(SleeperBars.SILL, SleeperBars.SIDE, new Place(at.out(), foot, side)),
                new CellJoint(SideBars.RAIL, SleeperBars.ROOF, new Place(over, at.head().up(), 0)),
                new CellJoint(SleeperBars.CORNER, SleeperBars.ROOF, new Place(over, at.head().up(), bars.inner())),
                new CellJoint(SleeperBars.SIDE, SleeperBars.ROOF, cell.sides().top(side)),
                new CellJoint(SleeperBars.SIDE, SleeperBars.WAIST, new Place(at.out(), waist,
                        side - bars.lines().size().side().deep() / 2)),
                new CellJoint(SleeperBars.CORNER, SleeperBars.WAIST, new Place(at.out(), waist, bars.inner())),
                new CellJoint(SideBars.RAIL, SleeperBars.OVER_LOCK, new Place(over, bars.railTop(), at.lock())),
                new CellJoint(SleeperBars.ROOF, SleeperBars.OVER_SIDE, new Place(over, bars.railTop(), side)),
                new CellJoint(SideBars.RAIL, SleeperBars.SHOULDER, bars.shoulder().getLast()),
                new CellJoint(SleeperBars.OVER_LOCK, SleeperBars.SHOULDER, bars.under(at.lock()).on()),
                new CellJoint(SleeperBars.OVER_SIDE, SleeperBars.SHOULDER, bars.under(side).on()),
                new CellJoint(SleeperBars.CORNER, SleeperBars.SHOULDER, bars.under(bars.back()).on()));
    }

    /** The plates: at a corner post's foot along its sill and across its floor, and at its head. */
    List<CellGusset> gussets() {
        final SafetyCell cell = bars.cell();
        final double out = cell.side().out();
        final double foot = cell.sides().sillTop();
        final Place way = bars.way(bars.inner());
        final Place under = bars.under(bars.back()).on();
        return List.of(
                new CellGusset("sleeper corner post foot gusset", SleeperBars.SILL, SleeperBars.CORNER,
                        new Place(out, foot, bars.inner()), AHEAD, UP, REACH),
                new CellGusset("sleeper corner post floor gusset", SleeperBars.CORNER, SleeperBars.BACK,
                        new Place(bars.postIn(foot), foot, bars.back()), UP, new Place(-1, 0, 0), REACH),
                new CellGusset("sleeper corner post head gusset", SleeperBars.SHOULDER, SleeperBars.CORNER,
                        under.plus(way.times((bars.inner() - under.along()) / way.along())), way, UP.times(-1),
                        REACH));
    }
}
