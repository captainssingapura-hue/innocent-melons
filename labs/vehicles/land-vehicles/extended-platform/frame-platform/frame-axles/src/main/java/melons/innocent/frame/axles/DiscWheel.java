package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's wheel, forged aluminium or pressed steel: a disc that stands well out of its barrel, bolted
 * flat to the hub, with a hole through its middle that the hub's pilot fits, one for each stud, and a ring of round
 * ones for the hand and the air.
 *
 * @param shapes what it is shaped with
 * @param thick  how thick its barrel is
 * @param disc   how thick its disc is
 * @param bore   how far round the hole through its middle is
 * @param studs  how many studs it is bolted on by
 * @param circle how far across the circle they stand on is
 * @param hole   how far round each one's hole is
 * @param cast   its holes for the hand, and what is between its disc and its barrel
 */
public record DiscWheel(Shapes shapes, double thick, double disc, double bore, int studs, double circle, double hole,
                 Cast cast)
        implements Rim {

    private static final int ROUND = 48;
    /** How far out of the wheel's axis the holes for the hand are. */
    private static final double HAND_OUT = 18.9;
    /** What keeps the tyre's beads on it: how thick, and how high. */
    private static final double LIP = 1;
    private static final double HIGH = 1.3;
    /** How far out the flat of its disc reaches. */
    private static final double FLAT = 22.4;

    /**
     * How many holes for the hand there are, how far round each is, and how thick the sheet from the disc back to the
     * barrel is: nought for a forged one, thick there.
     */
    public record Cast(int hands, double round, double sheet) {
    }

    /** One with ten small ones, as forged wheels have. */
    public DiscWheel(final Shapes shapes, final double thick, final double disc, final double bore, final int studs,
              final double circle, final double hole) {
        this(shapes, thick, disc, bore, studs, circle, hole, new Cast(10, 2, 0));
    }

    @Override
    public Mesh mesh(final WheelSize size, final double mount) {
        final double inside = inside(size);
        final Outlines outlines = new Outlines(ROUND);
        final List<List<Spot>> holes = new ArrayList<>(List.of(outlines.circle(new Spot(0, 0), bore)));
        holes.addAll(ring(studs, circle / 2, hole, 0));
        holes.addAll(ring(cast.hands(), HAND_OUT, cast.round(), 0.5));
        final double lip = barrel(size) / 2;
        return shapes.joined(List.of(lip(size, 1), lip(size, -1),
                shapes.band(new Vec3(0, 0, 0), inside, thick, barrel(size), 0, 360),
                new Plate(outlines.circle(new Spot(0, 0), FLAT), holes, new Vec3(mount + disc / 2, 0, 0),
                        new Vec3(0, 1, 0), new Vec3(0, 0, 1), disc).mesh(),
                new Turned(cast.sheet() > 0 ? pressed(mount, inside, lip) : forged(mount, inside, lip),
                        new Vec3(0, 0, 0), ROUND).mesh()));
    }

    /** The section of what is between its disc and its barrel, forged. */
    private List<Spot> forged(final double mount, final double inside, final double lip) {
        return List.of(new Spot(lip - 3, inside - 0.7), new Spot(mount - 0.2, FLAT - 1),
                new Spot(mount + disc - 0.1, FLAT - 0.8), new Spot(mount + disc - 0.1, FLAT + 0.2),
                new Spot(mount + 0.4, inside - 2.4), new Spot(lip - 1, inside + 0.2),
                new Spot(lip - 3, inside + 0.2));
    }

    /** The same of sheet, bent back from the disc's edge and welded in the barrel. */
    private List<Spot> pressed(final double mount, final double inside, final double lip) {
        final Spot from = new Spot(lip - 2, inside - 0.1);
        final Spot to = new Spot(mount + disc / 2, FLAT - 0.4);
        final double far = Math.hypot(to.u() - from.u(), to.v() - from.v());
        final double u = (from.v() - to.v()) / far * cast.sheet() / 2;
        final double v = (to.u() - from.u()) / far * cast.sheet() / 2;
        return List.of(new Spot(from.u() - u, from.v() - v), new Spot(to.u() - u, to.v() - v),
                new Spot(to.u() + u, to.v() + v), new Spot(from.u() + u, from.v() + v));
    }

    /** What keeps the tyre's bead on it, on one {@code side}. */
    private Mesh lip(final WheelSize size, final int side) {
        final double out = barrel(size) / 2;
        final double low = size.rimRadius() - 0.1;
        final double from = side > 0 ? out - LIP : -out;
        return new Turned(List.of(new Spot(from, low), new Spot(from + LIP, low), new Spot(from + LIP, low + HIGH),
                new Spot(from, low + HIGH)), new Vec3(0, 0, 0), ROUND).mesh();
    }

    private List<List<Spot>> ring(final int many, final double out, final double round, final double from) {
        final List<List<Spot>> all = new ArrayList<>();
        for (int k = 0; k < many; k++) {
            final double turn = 2 * Math.PI * (k + from) / many;
            all.add(new Outlines(16).circle(new Spot(out * Math.cos(turn), out * Math.sin(turn)), round));
        }
        return all;
    }
}
