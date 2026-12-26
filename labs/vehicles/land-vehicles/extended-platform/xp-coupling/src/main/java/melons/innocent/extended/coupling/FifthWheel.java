package melons.innocent.extended.coupling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A fifth wheel's casting: its deck, the two ramps the trailer is led up by, the rim under its edge, ribs across and
 * along, on each side two lugs it rocks between, the outer with an ear on it, and a bridge that ties its two halves
 * under the throat, low enough for the trailer's pin to run in over.
 *
 * @param at   the middle of its top, over the pins it rocks on: where the trailer's pin is
 * @param size how big it is
 */
record FifthWheel(Vec3 at, FifthWheelSize size) {

    static final Vec3 RIGHT = new Vec3(1, 0, 0);
    static final Vec3 UP = new Vec3(0, 1, 0);
    static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final int ROUND = 40;
    /** How far its lugs' tips are round the pins, how wide they are at the deck, and how much room the pins have. */
    private static final double TIP = 4.2;
    private static final double FOOT = 14;
    private static final double ROOM = 0.05;
    /** How far its rim stops short of its lugs. */
    private static final double CLEAR = 5;
    /** Where the ribs across are, and those along ahead of the front one; and how far out the jaws' room is. */
    private static final double ACROSS = 10;
    private static final double ALONG = 16;
    private static final double JAWS = 12.4;
    /** How deep the ramps' sides are at their ends. */
    private static final double END = 1.2;
    /** The bridge: how far behind the pin, how far under the top its own is, how thick and how long it is. */
    private static final double BRIDGE = -21.5;
    private static final double UNDER = 9.8;
    private static final double THICK = 2;
    private static final double BROAD = 5;

    /** All of it, each a closed form. */
    List<Mesh> meshes() {
        final DeckLines lines = new DeckLines(size);
        final List<List<Spot>> bores = List.of(bore(1), bore(-1));
        final List<Mesh> all = new ArrayList<>(List.of(flat(lines.deck(), bores, size.deck() / 2, size.deck())));
        for (final int side : List.of(1, -1)) {
            all.add(ramp(lines, side));
            for (final boolean front : List.of(true, false)) {
                all.add(flat(lines.rim(side, front, CLEAR), List.of(), size.deck() + size.rim() / 2, size.rim()));
            }
            all.addAll(sides(lines, side));
            all.addAll(ribs(lines, side));
            all.addAll(lugs(side));
        }
        all.addAll(bridge(lines));
        return all;
    }

    /** The hole on the {@code side} the pin goes through that a jaw turns on. */
    private List<Spot> bore(final int side) {
        return new Outlines(ROUND).circle(new Spot(side * LockJaw.PIN.u(), LockJaw.PIN.v()), LockJaw.ROUND + ROOM);
    }

    private Mesh flat(final List<Spot> outline, final List<List<Spot>> holes, final double down, final double thick) {
        return new Plate(outline, holes, at.minus(UP.times(down)), RIGHT, AHEAD, thick).mesh();
    }

    private Mesh ramp(final DeckLines lines, final int side) {
        final double slope = Math.toRadians(size.slope());
        return new Plate(lines.ramp(side), List.of(), at.plus(new Vec3(0, -size.deck() / 2, lines.hinge())), RIGHT,
                new Vec3(0, Math.sin(slope), Math.cos(slope)), size.deck()).mesh();
    }

    /** A ramp's two sides, and the throat's ahead of that. */
    private List<Mesh> sides(final DeckLines lines, final int side) {
        final double half = size.rib() / 2;
        final double hinge = lines.hinge();
        final double end = 3 - size.behind();
        final Spot far = lines.edge().getLast();
        final double low = size.deck() + (hinge - end) * Math.tan(Math.toRadians(size.slope()));
        final double out = far.u() * 0.93 - half;
        return List.of(wall(side, new Spot(far.u() - half, hinge), new Spot(out, end), low),
                wall(side, new Spot(lines.throat(hinge) + half, hinge), new Spot(lines.throat(end) + half, end), low),
                wall(side, new Spot(lines.opening().u() + half, lines.opening().v()),
                        new Spot(lines.throat(hinge) + half, hinge), size.deck()));
    }

    /**
     * An upright wall on the {@code side} from {@code a}, where it is as deep as the rim, to {@code b}, where its top
     * is {@code low} under the deck's and it is so deep too, or as deep as a ramp's end is if that is lower.
     */
    private Mesh wall(final int side, final Spot a, final Spot b, final double low) {
        final Vec3 from = new Vec3(side * a.u(), 0, a.v());
        final Vec3 way = new Vec3(side * b.u(), 0, b.v()).minus(from);
        final double deep = low > size.deck() ? END : size.rim();
        return new Plate(List.of(new Spot(0, -size.deck() - size.rim()), new Spot(way.length(), -low - deep),
                new Spot(way.length(), -low), new Spot(0, -size.deck())), List.of(), at.plus(from), way, UP,
                size.rib()).mesh();
    }

    /** Its ribs on the {@code side}: across ahead of the jaws and behind them, and two along. */
    private List<Mesh> ribs(final DeckLines lines, final int side) {
        final double front = size.ahead() * 0.86;
        return List.of(across(side, JAWS, size.over() * 0.41, ACROSS), across(side, JAWS, size.inner(), -ACROSS),
                across(side, lines.throat(lines.hinge()) + size.rib(), lines.edge().getLast().u() - size.rib(),
                        lines.hinge() + size.rib()),
                new Shapes(ROUND).box(new Vec3(at.x() + side * ALONG, middle(), at.z()
                        + (ACROSS + front) / 2), size.rib(), size.rim(), front - ACROSS));
    }

    private Mesh across(final int side, final double near, final double far, final double along) {
        return new Shapes(ROUND).box(new Vec3(at.x() + side * (near + far) / 2, middle(), at.z() + along), far - near,
                size.rim(), size.rib());
    }

    private double middle() {
        return at.y() - size.deck() - size.rim() / 2;
    }

    /** What it rocks between on the {@code side}: two lugs, and the ear on the outer. */
    private List<Mesh> lugs(final int side) {
        final double reach = size.pivot() - size.deck();
        final List<Mesh> all = new ArrayList<>();
        final double ear = size.over() / 2 - size.outer() - size.rib() / 2;
        all.add(lug(side * size.inner(), size.rib(), new Outlines(ROUND).tab(FOOT, reach, TIP), reach));
        all.add(lug(side * size.outer(), size.rib(), new Outlines(ROUND).tab(FOOT, reach, TIP), reach));
        all.add(lug(side * (size.over() - ear) / 2, ear, new Outlines(ROUND).circle(new Spot(0, reach), TIP * 0.72),
                reach));
        return all;
    }

    private Mesh lug(final double out, final double thick, final List<Spot> outline, final double reach) {
        return new Plate(outline, List.of(new Outlines(ROUND).circle(new Spot(0, reach), size.round() + ROOM)),
                at.plus(new Vec3(out, -size.deck(), 0)), AHEAD, UP.times(-1), thick).mesh();
    }

    /** What ties its halves under the throat: a bar across, and its two ends up to the throat's sides. */
    private List<Mesh> bridge(final DeckLines lines) {
        final Shapes shapes = new Shapes(ROUND);
        final double half = lines.throat(BRIDGE) + size.rib();
        final double deep = UNDER + THICK - size.deck();
        final List<Mesh> all = new ArrayList<>(List.of(shapes.box(at.plus(new Vec3(0, -UNDER - THICK / 2, BRIDGE)),
                2 * half, THICK, BROAD)));
        for (final int side : List.of(1, -1)) {
            all.add(shapes.box(at.plus(new Vec3(side * (half + size.rib() / 2), -size.deck() - deep / 2, BRIDGE)),
                    size.rib(), deep, BROAD));
        }
        return all;
    }
}
