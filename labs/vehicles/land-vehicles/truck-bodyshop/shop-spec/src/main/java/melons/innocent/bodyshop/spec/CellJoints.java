package melons.innocent.bodyshop.spec;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a cell's parts are joined, from its figures: its root the crossmember in the middle of the floor, that carries
 * the sills and lies on the floor rails; the rest from those up.
 *
 * @param cell the cell
 */
record CellJoints(SafetyCell cell) {

    List<CellJoint> all() {
        final List<CellJoint> all = new ArrayList<>();
        floor(all);
        sides(all);
        across(all);
        cell.gussets().forEach(g -> {
            all.add(new CellJoint(g.in(), g.name(), g.at()));
            all.add(new CellJoint(g.to(), g.name(), g.at()));
        });
        return all;
    }

    private void floor(final List<CellJoint> all) {
        final FloorBars under = cell.under();
        final FloorLines at = cell.floor();
        for (final int k : List.of(2, 0, 1, 3)) {
            final double along = at.across().get(k);
            final String across = FloorBars.crossmember(k);
            final Place end = new Place(under.sillIn(), under.crossUp(), along);
            final Place on = new Place(at.rail(), under.railTop(), along);
            final boolean root = across.equals(SafetyCell.ROOT);
            all.add(root ? new CellJoint(across, SideBars.SILL, end) : new CellJoint(SideBars.SILL, across, end));
            all.add(root ? new CellJoint(across, FloorBars.RAIL, on) : new CellJoint(FloorBars.RAIL, across, on));
        }
        final Place in = new Place(at.rail() + cell.sections().floor().wide() / 2, under.crossUp(), at.foot());
        all.add(new CellJoint(SideBars.SILL, FloorBars.FOOT, new Place(under.sillIn(), under.crossUp(), at.foot())));
        all.add(new CellJoint(FloorBars.RAIL, FloorBars.HOOP, new Place(at.rail(), under.railTop(), at.hoop())));
        all.add(new CellJoint(FloorBars.HOOP, FloorBars.FOOT, in));
        all.add(new CellJoint(FloorBars.HOOP, FloorBars.STRUT, new Place(at.strut().out(), under.hoopTop(),
                at.strut().along())));
    }

    private void sides(final List<CellJoint> all) {
        final SideLines at = cell.side();
        final SideBars side = cell.sides();
        for (final String post : List.of(SideBars.HINGE, SideBars.LOCK, SideBars.BACK)) {
            all.add(new CellJoint(SideBars.SILL, post, new Place(at.out(), side.sillTop(), along(post))));
        }
        all.add(new CellJoint(SideBars.HINGE, SideBars.PILLAR, new Place(at.out(), at.belt(), at.foot())));
        all.add(new CellJoint(SideBars.PILLAR, SideBars.RAIL, at.head()));
        for (final String post : List.of(SideBars.LOCK, SideBars.BACK)) {
            all.add(new CellJoint(SideBars.RAIL, post, side.top(along(post))));
        }
    }

    private void across(final List<CellJoint> all) {
        final CrossLines at = cell.across();
        final CrossBars across = cell.crossing();
        all.add(new CellJoint(SideBars.HINGE, CrossBars.COWL, new Place(across.postIn(), at.cowl().up(),
                at.cowl().side())));
        all.add(new CellJoint(CrossBars.COWL, FloorBars.STRUT, new Place(cell.floor().strut().out(),
                at.cowl().up() - cell.sections().beam().deep() / 2, cell.floor().strut().along())));
        all.add(new CellJoint(SideBars.RAIL, CrossBars.HEADER, new Place(across.railIn(), at.header().up(),
                at.header().side())));
        for (int k = 0; k < at.bows().size(); k++) {
            all.add(new CellJoint(SideBars.RAIL, CrossBars.bow(k), new Place(across.railIn(), at.arch().up(),
                    at.bows().get(k))));
        }
        all.add(new CellJoint(SideBars.BACK, CrossBars.BEAM, new Place(across.postIn(), at.backBeam(),
                cell.side().back())));
    }

    private double along(final String post) {
        final SideLines at = cell.side();
        return switch (post) {
            case SideBars.HINGE -> at.hinge();
            case SideBars.LOCK -> at.lock();
            default -> at.back();
        };
    }
}
