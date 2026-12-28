package melons.innocent.bodyshop.spec;

import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.frame.truck.spec.CabKind;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * What covers a cab, said as outlines and faces, from the safety cell it is on; in the cab's own frame, in centimetres.
 * Its sides stand two to five millimetres off the posts, for the glue; upright to the belt, leaning in over that, and
 * upright again over the doors. The openings in a day cab's back, and how high up a sleeper's windows begin, are
 * chosen.
 *
 * @param cell   the cell
 * @param door   its doors
 * @param screen its windscreen
 * @param roof   its roof cap
 * @param low    how high the lower edges of its sides are
 */
public record CabSkins(SafetyCell cell, DoorLines door, ScreenLines screen, RoofLines roof, double low) {

    /** How far apart two edges are that meet, one skin's and another's. */
    public static final double GAP = 0.4;
    /** How far behind the cell a back's skin is. */
    public static final double OFF = 0.1;
    private static final double SILL = 102.05;
    private static final double BELT = 101.7;
    private static final double HEAD = 95.5;
    private static final double HEAD_UP = 163;
    /** How much a mould leans, to let go of what is cast in it. */
    private static final double DRAFT = 0.0015;
    /** Where a sleeper's side begins, on the lock post. */
    private static final double JOINT = 12;

    /** Those on {@code cell}. */
    public CabSkins(final SafetyCell cell) {
        this(cell, new DoorLines(), new ScreenLines(), new RoofLines(cell), -2.8);
    }

    /** How far out the inner faces of its sides are, {@code up}. */
    public double out(final double up) {
        final double sill = cell.sections().sill().deep();
        final double belt = cell.side().belt();
        if (up <= sill) {
            return SILL;
        }
        if (up <= belt) {
            return SILL + (BELT - SILL) * (up - sill) / (belt - sill);
        }
        return up <= HEAD_UP ? BELT + (HEAD - BELT) * (up - belt) / (HEAD_UP - belt) : HEAD - DRAFT * (up - HEAD_UP);
    }

    /** Where the roof cap is, its rib's ends {@code along}, {@code out} as those are counted. */
    public Place over(final double along, final double out) {
        return roof.at(along, out, this, cell.thick().of(new CabParts.RoofCap()));
    }

    /** Where its windscreen is, {@code out} of the way to its side and {@code high} of the way to its top. */
    public Place ahead(final double out, final double high) {
        final Place on = screen.on(out, high);
        return new Place(out * (out(on.up()) - screen.in()), on.up(), on.along());
    }

    /**
     * The outline of the skin over a cab's side, along and up: round its door and the windscreen's side, and on ahead
     * under that to beside the bonnet's back edge.
     */
    public Traced side() {
        final double front = new FrontWall(cell).front() + 0.9;
        final double back = cell.sleeper().isPresent() ? JOINT + GAP / 2 : end() - 0.2;
        final List<Double> on = new ArrayList<>(List.of(back, front, front, front + 9.6, front + 8.6,
                front + 3.6, screen.ahead(screen.side().up()) + 0.4));
        final List<Double> up = new ArrayList<>(List.of(low, low, cell.sections().sill().deep(), 70.0, 79.5, 87.6,
                screen.side().up()));
        final double under = GAP + cell.thick().of(new CabParts.RoofCap()) / 4;
        final double top = roof.seam().of(roof.front()) - under;
        on.add(screen.ahead(top) + 0.4);
        up.add(top);
        roof.seam().at().reversed().stream().filter(a -> a < roof.front() && a >= 90).forEach(a -> {
            on.add(a);
            up.add(roof.seam().of(a) - under);
        });
        on.add(back);
        up.add(roof.seam().of(back) - under);
        return new Traced(on, up);
    }

    /** That of the skin over a sleeper's side. */
    public Optional<Traced> behind() {
        return cell.sleeper().map(s -> new Traced(end() - 0.2, JOINT - GAP / 2, low, roof.seam().of(0) - GAP));
    }

    /** A sleeper's window, along and up; its locker's door; and the window up in its roof. */
    public Traced window() {
        return new Traced(-106, -38.5, 91, 154).rounded(10);
    }

    public Traced locker() {
        return new Traced(-109, -34, 16.5, 51.5).rounded(4);
    }

    public Traced high() {
        return new Traced(List.of(-98.0, -36.0, -36.0, -98.0), List.of(194.0, 194.0, 226.0, 236.0)).rounded(9);
    }

    /** An outline up in the roof's side, {@code from} along and up, as along and counted out. */
    public Traced counted(final Traced from) {
        final List<Double> out = new ArrayList<>();
        for (int k = 0; k < from.on().size(); k++) {
            out.add(roof.counted(from.on().get(k), from.up().get(k)));
        }
        return new Traced(from.on(), out);
    }

    /** The right one of the windows in a day cab's back, across and up. */
    public Traced rear() {
        return new Traced(12, 76, 95, 150).rounded(8);
    }

    /** The outline of its back, across and up: cut out below where the seats are that its springs bear. */
    public Traced back() {
        final CabStance stance = new CabStance(cell.sleeper().isPresent() ? CabKind.SLEEPER : CabKind.DAY);
        final double in = stance.seat().in() - 0.6;
        final double out = stance.seat().out() + 0.6;
        final double over = stance.seat().top() - stance.under() + 0.6;
        final double top = roof.seam().of(0) - GAP;
        final List<Place> right = new ArrayList<>(List.of(new Place(in, low, 0), new Place(in, over, 0),
                new Place(out, over, 0), new Place(out, low, 0)));
        for (final double up : new double[] {low, cell.sections().sill().deep(), cell.side().belt(), HEAD_UP, top}) {
            right.add(new Place(out(up) - 0.05, up, 0));
        }
        return both(right);
    }

    /** That of its floor, across and along: round the engine's cover, and clear of the plates in its back corners. */
    public Traced floor() {
        final FrontWall wall = new FrontWall(cell);
        final double back = end() + 0.1;
        final double side = cell.side().out() - cell.sections().hinge().wide() / 2 - 0.1;
        final double hoop = wall.hoopBack().along() - 1;
        final List<Place> right = new ArrayList<>();
        final List<Double> at = List.of(wall.coverEnd().along() - wall.cover().rim() - GAP, 112.6, 118.0, 125.0, 133.0,
                hoop);
        for (final double along : at) {
            right.add(new Place(wall.cover().half().of(along) + 0.8, along, 0));
        }
        right.addAll(List.of(new Place(wall.hoopOut() + 0.2, hoop, 0), new Place(wall.hoopOut() + 0.2,
                wall.front() - 0.1, 0), new Place(side, wall.front() - 0.1, 0)));
        cell.gussets().stream().filter(this::stands).sorted(Comparator.comparingDouble(g -> -g.at().along()))
                .forEach(g -> right.addAll(slot(g, side)));
        right.add(new Place(side, back, 0));
        return both(right.reversed());
    }

    /** Whether {@code plate} stands on what the floor lies on, across. */
    private boolean stands(final CellGusset plate) {
        return plate.one().up() > 0.9 && plate.other().across() < -0.9;
    }

    /** The slot in the floor's side round {@code plate}. */
    private List<Place> slot(final CellGusset plate, final double side) {
        final double in = plate.at().across() - plate.reach() - GAP;
        final double half = cell.thick().of(new CabParts.CornerGusset()) / 2 + GAP;
        final double at = plate.at().along();
        return List.of(new Place(side, at + half, 0), new Place(in, at + half, 0), new Place(in, at - half, 0),
                new Place(side, at - half, 0));
    }

    /** How far along the outside of its cell's back is. */
    public double end() {
        return cell.sleeper().map(s -> -s.length()).orElse(0.0);
    }

    /** An outline from its right half, from the middle out and up, or from outside in, round to the left. */
    private Traced both(final List<Place> right) {
        final List<Place> all = new ArrayList<>(right);
        right.reversed().forEach(p -> all.add(p.mirrored()));
        return new Traced(all.stream().map(Place::across).toList(), all.stream().map(Place::up).toList());
    }
}
