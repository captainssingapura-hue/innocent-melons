package melons.innocent.bodyshop.spec;

import melons.innocent.bodyshop.existences.CabParts;

import java.util.List;

/**
 * A side frame's bars, from its figures: the sill, the posts standing on it, and the roof rail that lies on them; the
 * windscreen pillar and that rail cut to each other halfway through the angle between them.
 *
 * @param lines    where they run
 * @param sections how big they are
 */
record SideBars(SideLines lines, CellSections sections) {

    static final String SILL = "sill";
    static final String HINGE = "hinge post";
    static final String PILLAR = "windscreen pillar";
    static final String RAIL = "roof rail";
    static final String LOCK = "lock post";
    static final String BACK = "back post";
    private static final Place ACROSS = new Place(1, 0, 0);
    private static final Place UP = new Place(0, 1, 0);
    private static final Place AHEAD = new Place(0, 0, 1);

    List<CellBar> all() {
        final Place sill = new Place(lines.sillOut(), sections.sill().deep() / 2, 0);
        final Place sillEnd = sill.plus(AHEAD.times(lines.sillFront()));
        final Place foot = new Place(lines.out(), lines.belt(), lines.foot());
        final Place head = lines.head();
        final Place mitre = head.minus(foot).unit().minus(AHEAD);
        final Place hinge = new Place(lines.out(), sillTop(), lines.hinge());
        final Place hingeTop = new Place(lines.out(), lines.belt(), lines.hinge());
        return List.of(
                new CellBar(SILL, new CabParts.Sill(), true, List.of(sill, sillEnd), sections.sill(), ACROSS,
                        new Cut(sill, AHEAD), new Cut(sillEnd, AHEAD)),
                new CellBar(HINGE, new CabParts.HingePost(), true, List.of(hinge, hingeTop), sections.hinge(), ACROSS,
                        new Cut(hinge, UP), new Cut(hingeTop, UP)),
                new CellBar(PILLAR, new CabParts.WindscreenPillar(), true, List.of(foot, head), sections.pillar(),
                        ACROSS, new Cut(foot, UP), new Cut(head, mitre)),
                new CellBar(RAIL, new CabParts.RoofRail(), true, List.of(head, end()), sections.rail(), ACROSS,
                        new Cut(head, mitre), new Cut(end(), AHEAD)),
                post(LOCK, new CabParts.LockPost(), lines.lock(), sections.lock()),
                post(BACK, new CabParts.BackPost(), lines.back(), sections.back()));
    }

    /** How high the sill's top is. */
    double sillTop() {
        return sections.sill().deep();
    }

    /** How high the roof rail's underside is. */
    double railUnder() {
        return lines.head().up() - sections.rail().deep() / 2;
    }

    /** Where the post at {@code along} meets the roof rail. */
    Place top(final double along) {
        return new Place(lines.head().across(), railUnder(), along);
    }

    /** The way a post leans over the belt, downward. */
    Place lean() {
        return new Place(lines.out(), lines.belt(), 0).minus(top(0)).unit();
    }

    /** The way the windscreen pillar runs, downward. */
    Place slant() {
        return new Place(lines.out(), lines.belt(), lines.foot()).minus(lines.head()).unit();
    }

    private Place end() {
        return new Place(lines.head().across(), lines.head().up(), 0);
    }

    /** A post at {@code along}, upright to the belt and leaning in over it, from the sill to under the roof rail. */
    private CellBar post(final String name, final com.example.fxsuite.taxonomy.Leaf<?> kind, final double along,
                         final BoxSection section) {
        final Place foot = new Place(lines.out(), sillTop(), along);
        return new CellBar(name, kind, true, List.of(foot, new Place(lines.out(), lines.belt(), along), top(along)),
                section, ACROSS, new Cut(foot, UP), new Cut(top(along), UP));
    }
}
