package melons.innocent.bodyshop.spec;

import melons.innocent.bodyshop.existences.CabParts;

import java.util.ArrayList;
import java.util.List;

/**
 * What the floor lies on, from its figures: the floor rails lowest, the crossmembers on them from sill to sill, and
 * ahead of those the hoop over the engine's end, that stands on the rails and is held from the sills and the cowl.
 *
 * @param lines    where they run
 * @param side     where the sills are
 * @param cowl     how high the cowl beam's middle is
 * @param sections how big they are
 */
record FloorBars(FloorLines lines, SideLines side, double cowl, CellSections sections) {

    static final String RAIL = "floor rail";
    static final String FOOT = "foot beam";
    static final String HOOP = "engine hoop";
    static final String STRUT = "hoop strut";
    private static final Place ACROSS = new Place(1, 0, 0);
    private static final Place UP = new Place(0, 1, 0);
    private static final Place AHEAD = new Place(0, 0, 1);
    private static final List<String> CROSSMEMBERS = List.of("back floor crossmember",
            "floor crossmember between the lock posts", "middle floor crossmember", "front floor crossmember");

    /** What the crossmember {@code k} from the back is called. */
    static String crossmember(final int k) {
        return CROSSMEMBERS.get(k);
    }

    List<CellBar> all() {
        final List<CellBar> all = new ArrayList<>();
        final Place back = new Place(lines.rail(), sections.floor().deep() / 2, 0);
        final Place front = back.plus(AHEAD.times(lines.front()));
        all.add(new CellBar(RAIL, new CabParts.FloorRail(), true, List.of(back, front), sections.floor(), ACROSS,
                new Cut(back, AHEAD), new Cut(front, AHEAD)));
        for (int k = 0; k < lines.across().size(); k++) {
            final Place end = new Place(sillIn(), crossUp(), lines.across().get(k));
            all.add(new CellBar(crossmember(k), new CabParts.FloorCrossmember(), false, List.of(end, end.mirrored()),
                    sections.across(), AHEAD, new Cut(end, ACROSS), new Cut(end.mirrored(), ACROSS)));
        }
        final Place out = new Place(sillIn(), crossUp(), lines.foot());
        final Place in = new Place(lines.rail() + sections.floor().wide() / 2, crossUp(), lines.foot());
        all.add(new CellBar(FOOT, new CabParts.FootBeam(), true, List.of(out, in), sections.across(), AHEAD,
                new Cut(out, ACROSS), new Cut(in, ACROSS)));
        final Place leg = new Place(lines.rail(), railTop(), lines.hoop());
        final Place corner = new Place(lines.rail(), lines.over(), lines.hoop());
        all.add(new CellBar(HOOP, new CabParts.EngineHoop(), false, List.of(leg, corner, corner.mirrored(),
                leg.mirrored()), sections.floor(), AHEAD, new Cut(leg, UP), new Cut(leg.mirrored(), UP)));
        final Place low = new Place(lines.strut().out(), hoopTop(), lines.strut().along());
        final Place high = new Place(lines.strut().out(), cowl - sections.beam().deep() / 2, lines.strut().along());
        all.add(new CellBar(STRUT, new CabParts.HoopStrut(), true, List.of(low, high), sections.strut(), ACROSS,
                new Cut(low, UP), new Cut(high, UP)));
        return all;
    }

    /** How far out the sills' inner faces are. */
    double sillIn() {
        return side.sillOut() - sections.sill().wide() / 2;
    }

    /** How high the floor rails' tops are. */
    double railTop() {
        return sections.floor().deep();
    }

    /** How high the crossmembers' middles are. */
    double crossUp() {
        return railTop() + sections.across().deep() / 2;
    }

    /** How high the hoop's top is. */
    double hoopTop() {
        return lines.over() + sections.floor().deep() / 2;
    }
}
