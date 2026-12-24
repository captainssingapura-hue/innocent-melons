package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sheet;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A wheel gas goes through between its blades, from its rim to its nose or the other way: a hub that curves from its
 * back out along its line, and on that its blades, each from the hub out to where the casing round it is, turned as it
 * goes. Along its line is from its back to its nose.
 *
 * @param hub    where its blades stand on it, from its rim to its nose: so far along, and so far out
 * @param tip    where they end, as many places
 * @param turned how far on round each of those places is, in degrees
 * @param blades how many it has
 * @param thick  how thick they are
 * @param bore   how far round the hole through it is
 * @param round  how many flat sides it is round in
 */
public record BladedWheel(List<Spot> hub, List<Spot> tip, List<Double> turned, int blades, double thick, double bore,
                          int round) {

    /** How many places a blade is drawn by from its hub out; how far its foot is let into the hub. */
    private static final int OUT = 4;
    private static final double LET = 0.03;

    public BladedWheel {
        hub = List.copyOf(hub);
        tip = List.copyOf(tip);
        turned = List.copyOf(turned);
        if (hub.size() != tip.size() || hub.size() != turned.size()) {
            throw new IllegalArgumentException("a blade's hub, tip and turn at as many places");
        }
    }

    /** How far round it is. */
    public double reach() {
        return Math.max(hub.getFirst().v(), tip.stream().mapToDouble(Spot::v).max().orElseThrow());
    }

    /** How far along its nose is. */
    public double nose() {
        return hub.getLast().u();
    }

    /** It, its back at {@code from}, its nose {@code way} from there. */
    public Mesh mesh(final Vec3 from, final Vec3 way) {
        final Vec3 along = way.unit();
        final List<Spot> outline = new ArrayList<>(List.of(new Spot(0, bore), new Spot(0, hub.getFirst().v())));
        outline.addAll(hub);
        outline.add(new Spot(nose(), bore));
        final List<Mesh> made = new ArrayList<>(List.of(new Lathed(from, along, outline, round).mesh()));
        for (int b = 0; b < blades; b++) {
            made.add(blade(from, along, 360.0 * b / blades));
        }
        return new Shapes(round).joined(made);
    }

    private Mesh blade(final Vec3 from, final Vec3 along, final double first) {
        final Vec3 any = Math.abs(along.y()) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
        final Vec3 a = along.cross(any).unit();
        final Vec3 b = along.cross(a);
        final List<List<Vec3>> rows = new ArrayList<>();
        for (int i = 0; i < hub.size(); i++) {
            final double turn = Math.toRadians(first + turned.get(i));
            final Vec3 out = a.times(Math.cos(turn)).plus(b.times(Math.sin(turn)));
            final Spot foot = hub.get(i);
            final Spot end = tip.get(i);
            final List<Vec3> row = new ArrayList<>();
            for (int j = 0; j < OUT; j++) {
                final double share = -LET + (1 + LET) * j / (OUT - 1);
                row.add(from.plus(along.times(foot.u() + (end.u() - foot.u()) * share))
                        .plus(out.times(foot.v() + (end.v() - foot.v()) * share)));
            }
            rows.add(row);
        }
        return new Sheet(rows, thick).mesh();
    }
}
