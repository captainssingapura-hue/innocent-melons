package melons.innocent.bodyshop.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.bodyshop.existences.CabParts;

import java.util.ArrayList;
import java.util.List;

/**
 * The bars of the box behind a cab to sleep in, from its figures and the cab's: its sills and its floor rails go on
 * from the cab's; posts stand on those, its corner posts right up to its roof's edge; and its roof goes on ahead over
 * the cab, its edge coming down on the roof rail over the door.
 *
 * @param lines where they run
 * @param cell  the cab's cell
 */
record SleeperBars(SleeperLines lines, SafetyCell cell) {

    static final String SILL = "sleeper sill";
    static final String RAIL = "sleeper floor rail";
    static final String BACK = "back sleeper crossmember";
    static final String CORNER = "sleeper corner post";
    static final String SIDE = "sleeper side post";
    static final String WAIST = "sleeper waist rail";
    static final String ROOF = "sleeper roof rail";
    static final String SHOULDER = "shoulder rail";
    static final String OVER_LOCK = "roof post over the lock post";
    static final String OVER_SIDE = "roof post over the sleeper's side post";
    private static final Place ACROSS = new Place(1, 0, 0);
    private static final Place UP = new Place(0, 1, 0);
    private static final Place AHEAD = new Place(0, 0, 1);
    /** How much room is left between a bar and the roof over it. */
    private static final double ROOM = 1;

    /** What the crossmember {@code k} is called, from the front. */
    static String crossmember(final int k) {
        return "sleeper crossmember " + (k + 1);
    }

    /** What the bow {@code k} is called, from the back. */
    static String bow(final int k) {
        return "raised roof bow " + (k + 1);
    }

    /** What the beam {@code k} across its back is called, from the lowest. */
    static String beam(final int k) {
        return "sleeper back beam " + (k + 1);
    }

    List<CellBar> all() {
        final List<CellBar> all = new ArrayList<>(floor());
        all.addAll(posts());
        final Place from = new Place(cell.side().head().across(), cell.side().head().up(), 0);
        all.add(new CellBar(ROOF, new CabParts.RoofRail(), true, List.of(from, from.plus(AHEAD.times(inner()))),
                cell.sections().rail(), ACROSS, new Cut(from, AHEAD), new Cut(from.plus(AHEAD.times(inner())), AHEAD)));
        final List<Place> edge = shoulder();
        all.add(new CellBar(SHOULDER, new CabParts.ShoulderRail(), true, edge, lines.size().shoulder(), ACROSS,
                new Cut(edge.getFirst(), AHEAD), new Cut(edge.getLast(), UP)));
        for (int k = 0; k < bows().size(); k++) {
            all.add(bow(k, bows().get(k)));
        }
        for (int k = 0; k < lines.beams().size(); k++) {
            final Place end = new Place(postIn(lines.beams().get(k)), lines.beams().get(k), back());
            all.add(level(beam(k), new CabParts.BackBeam(), end, cell.sections().floor()));
        }
        return all;
    }

    private List<CellBar> floor() {
        final CellSections big = cell.sections();
        final Place sill = new Place(cell.side().sillOut(), big.sill().deep() / 2, 0);
        final Place rail = new Place(cell.floor().rail(), big.floor().deep() / 2, 0);
        final Place whole = AHEAD.times(-lines.length());
        final List<CellBar> all = new ArrayList<>(List.of(
                new CellBar(SILL, new CabParts.Sill(), true, List.of(sill, sill.plus(whole)), big.sill(), ACROSS,
                        new Cut(sill, AHEAD), new Cut(sill.plus(whole), AHEAD)),
                new CellBar(RAIL, new CabParts.FloorRail(), true, List.of(rail, rail.plus(whole)), big.floor(), ACROSS,
                        new Cut(rail, AHEAD), new Cut(rail.plus(whole), AHEAD))));
        for (int k = 0; k <= lines.across().size(); k++) {
            final boolean last = k == lines.across().size();
            all.add(level(last ? BACK : crossmember(k), new CabParts.FloorCrossmember(), new Place(cell.under()
                    .sillIn(), cell.under().crossUp(), last ? back() : lines.across().get(k)), big.across()));
        }
        return all;
    }

    private List<CellBar> posts() {
        final SideLines at = cell.side();
        final Place foot = new Place(at.out(), cell.sides().sillTop(), 0);
        final Place belt = new Place(at.out(), at.belt(), 0);
        final Place corner = AHEAD.times(back());
        final Place side = AHEAD.times(lines.side());
        final Place waist = new Place(at.out(), lines.waist(), 0);
        final Place ahead = waist.plus(AHEAD.times(lines.side() - lines.size().side().deep() / 2));
        return List.of(
                new CellBar(CORNER, new CabParts.CornerPost(), true, List.of(foot.plus(corner), belt.plus(corner),
                        at.head().plus(AHEAD.times(back() - at.head().along())), on(back())), lines.size().corner(),
                        ACROSS, new Cut(foot.plus(corner), UP), under(back())),
                new CellBar(SIDE, new CabParts.SidePost(), true, List.of(foot.plus(side), belt.plus(side),
                        cell.sides().top(lines.side())), lines.size().side(), ACROSS, new Cut(foot.plus(side), UP),
                        new Cut(cell.sides().top(lines.side()), UP)),
                new CellBar(WAIST, new CabParts.WaistRail(), true, List.of(ahead, waist.plus(AHEAD.times(inner()))),
                        lines.size().waist(), ACROSS, new Cut(ahead, AHEAD),
                        new Cut(waist.plus(AHEAD.times(inner())), AHEAD)),
                roofPost(OVER_LOCK, at.lock()), roofPost(OVER_SIDE, lines.side()));
    }

    private CellBar roofPost(final String name, final double along) {
        final Place foot = new Place(cell.side().head().across(), railTop(), along);
        return new CellBar(name, new CabParts.RoofPost(), true, List.of(foot, on(along)), lines.size().post(), ACROSS,
                new Cut(foot, UP), under(along));
    }

    /** The bow {@code along}: from the inner face of one shoulder rail to the other's, as the roof over it curves. */
    private CellBar bow(final int k, final double along) {
        final RaisedRoof roof = lines.roof();
        final BoxSection size = cell.sections().bow();
        final double clear = ROOM + size.deep() / 2 + size.wide() / 2 * Math.abs(roof.steep(roof.middle(), along));
        final double end = roofIn();
        final List<Place> half = new ArrayList<>(List.of(new Place(end, on(along).up(), along)));
        for (final double share : new double[] {0.72, 0.36}) {
            half.add(new Place(end * share, roof.up(end * share, along) - clear, along));
        }
        final List<Place> line = new ArrayList<>(half);
        half.reversed().forEach(p -> line.add(p.mirrored()));
        return new CellBar(bow(k), new CabParts.RoofBow(), false, line, size, AHEAD, new Cut(line.getFirst(), ACROSS),
                new Cut(line.getLast(), ACROSS));
    }

    private CellBar level(final String name, final Leaf<?> kind, final Place end, final BoxSection size) {
        return new CellBar(name, kind, false, List.of(end, end.mirrored()), size, AHEAD, new Cut(end, ACROSS),
                new Cut(end.mirrored(), ACROSS));
    }

    /** The middle line of the rail at the roof's edge, from its back end to where it comes down on the roof rail. */
    List<Place> shoulder() {
        final List<Double> along = new ArrayList<>(List.of(-lines.length()));
        along.addAll(lines.bends());
        final List<Place> all = new ArrayList<>(lines.roof().edged(lines.size().shoulder().deep() / 2 + ROOM,
                cell.side().head().across(), along));
        final Place first = all.removeFirst();
        all.addFirst(new Place(first.across(), first.up(), -lines.length()));
        final Place last = all.getLast();
        final Place way = last.minus(all.get(all.size() - 2));
        all.set(all.size() - 1, last.plus(way.times((railTop() - last.up()) / way.up())));
        return all;
    }

    /** Where that is {@code along}. */
    Place on(final double along) {
        final Place from = run(along);
        final Place way = way(along);
        return from.plus(way.times((along - from.along()) / way.along()));
    }

    /** Where it begins, of its straight runs the one over {@code along}, and the way that goes. */
    private Place run(final double along) {
        return shoulder().stream().filter(p -> p.along() <= along).reduce((a, b) -> b).orElseThrow();
    }

    Place way(final double along) {
        final List<Place> all = shoulder();
        final int k = all.indexOf(run(along));
        return all.get(k + 1).minus(all.get(k)).unit();
    }

    /** Flat under it there, for a post to be cut to. */
    Cut under(final double along) {
        final Place way = way(along);
        final Place up = new Place(0, way.along(), -way.up());
        return new Cut(on(along).minus(up.times(lines.size().shoulder().deep() / 2)), up);
    }

    /** Every bow, the back one first. */
    List<Double> bows() {
        final List<Double> all = new ArrayList<>(List.of(back()));
        all.addAll(lines.bows());
        return all;
    }

    /** How far along the middles of its back corner posts are, and their front faces. */
    double back() {
        return lines.size().corner().deep() / 2 - lines.length();
    }

    double inner() {
        return back() + lines.size().corner().deep() / 2;
    }

    /** How high the roof rail's top is. */
    double railTop() {
        return cell.side().head().up() + cell.sections().rail().deep() / 2;
    }

    /** How far out the shoulder rails' inner faces are. */
    double roofIn() {
        return cell.side().head().across() - lines.size().shoulder().wide() / 2;
    }

    /** How far out the corner posts' inner faces are, {@code up} where they are upright. */
    double postIn(final double up) {
        final SideLines at = cell.side();
        return (up <= at.belt() ? at.out() : at.head().across()) - lines.size().corner().wide() / 2;
    }
}
