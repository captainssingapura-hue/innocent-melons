package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Moved;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * A truck's air spring: a rubber bellows bolted under the frame at its top, and rolled down over the piston it stands
 * on at its foot, further the more it is pressed together. In centimetres.
 *
 * @param round  how far round the bellows is
 * @param piston how high the piston is
 * @param top    how far round that is at its top
 * @param acts   how far round what its air pushes on is, which is less than the bellows
 */
public record AirBag(double round, double piston, double top, double acts) {

    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int ROUND = 36;
    private static final double WALL = 0.6;
    private static final double GAP = 0.05;
    /** How far down the piston it is rolled, pressed right together; how much less for each it is drawn out. */
    private static final double ROLLED = 4.5;
    private static final double SHUT = 3;
    private static final double LESS = 0.18;
    private static final double LEAST = 0.9;

    /** The long sleeper tractor's, chosen. */
    AirBag() {
        this(12.7, 6, 8.75, 11.5);
    }

    /**
     * The bellows between the piston's top {@code from}, tipped as {@code leaf} has been, and what it pushes up on,
     * {@code to}, which is level: so it lies on each, and bends between them.
     */
    public Mesh bellows(final Vec3 from, final Moved leaf, final Vec3 to) {
        final double high = to.y() - from.y() - GAP;
        final double low = -Math.max(LEAST, ROLLED - Math.max(0, high - SHUT) * LESS);
        final double in = round - WALL;
        return bent(from, leaf, to, List.of(new Spot(GAP, 0.3), new Spot(GAP, top + 0.2),
                new Spot(low + 0.9, top + 0.3), new Spot(low, top + 1.3), new Spot(low, round - 1.1),
                new Spot(low + 1.1, round), new Spot(high - 1.2, round), new Spot(high, round - 1.2),
                new Spot(high, 0.3), new Spot(high - WALL, 0.3), new Spot(high - WALL, in - 0.9),
                new Spot(high - 1.5, in), new Spot(low + 1.4, in), new Spot(low + WALL, in - 0.8),
                new Spot(low + WALL, top + 1.6), new Spot(low + 1.2, top + 0.9), new Spot(GAP + WALL, top + 0.8),
                new Spot(GAP + WALL, 0.3)));
    }

    /** An {@code outline} swept round, each place of it up from the piston and out, the more level the higher. */
    private Mesh bent(final Vec3 from, final Moved leaf, final Vec3 to, final List<Spot> outline) {
        final Forming forming = new Forming(from.plus(to).times(0.5));
        final double high = to.y() - from.y();
        for (int i = 0; i < outline.size(); i++) {
            final Spot here = outline.get(i);
            final Spot next = outline.get((i + 1) % outline.size());
            final Spot way = here.to(next);
            for (int k = 0; k < ROUND; k++) {
                final Vec3 p = out(k);
                final Vec3 q = out(k + 1);
                final int one = forming.point(at(from, leaf, to, high, here, p), facing(way, p));
                final int two = forming.point(at(from, leaf, to, high, here, q), facing(way, q));
                final int three = forming.point(at(from, leaf, to, high, next, q), facing(way, q));
                final int four = forming.point(at(from, leaf, to, high, next, p), facing(way, p));
                forming.faced(one, two, three);
                forming.faced(one, three, four);
            }
        }
        return forming.formed();
    }

    private Vec3 at(final Vec3 from, final Moved leaf, final Vec3 to, final double high, final Spot spot,
                    final Vec3 out) {
        final double share = Math.clamp(spot.u() / high, 0, 1);
        final Vec3 low = from.plus(leaf.turned(out.times(spot.v()).plus(UP.times(spot.u()))));
        final Vec3 level = to.plus(out.times(spot.v())).plus(UP.times(spot.u() - high));
        return low.times(1 - share).plus(level.times(share));
    }

    /** Which way a face of it looks: its outline is drawn with what is solid on its left. */
    private Vec3 facing(final Spot way, final Vec3 out) {
        return UP.times(-way.v()).plus(out.times(way.u()));
    }

    private Vec3 out(final int k) {
        final double turn = 2 * Math.PI * (k % ROUND) / ROUND;
        return new Vec3(Math.cos(turn), 0, Math.sin(turn));
    }

    /** The piston, hollow, standing on {@code base}. */
    public Mesh stood(final Vec3 base) {
        return new Lathed(base, new Vec3(0, 1, 0), List.of(new Spot(0, top - 1.5), new Spot(0, top - 0.6),
                new Spot(piston, top), new Spot(piston, 0.3), new Spot(piston - 0.9, 0.3),
                new Spot(piston - 0.9, top - 0.9)), ROUND).mesh();
    }

    /** Its air, in bar over the air's outside, carrying {@code newtons}. */
    public double pressure(final double newtons) {
        return newtons / (Math.PI * acts * acts * 1e-4) / 1e5;
    }
}
