package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Spot;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's tyre for an axle that steers, its axle across: hollow, its
 * tread flat across with straight grooves round it between the ribs, its walls bulging out over the rim. In
 * centimetres, one closed form.
 *
 * @param size    how big it is
 * @param rim     how far out from its middle its beads are
 * @param tread   how far its tread reaches
 * @param grooves how many grooves there are
 * @param wide    how wide each is
 * @param deep    how deep
 */
public record RibTyre(WheelSize size, double rim, double tread, int grooves, double wide, double deep) {

    private static final int ROUND = 96;
    private static final int STEPS = 8;
    private static final double GAP = 0.05;
    /** How much rubber is under its grooves, in its walls and round its beads. */
    private static final double CROWN = 1.7;
    private static final double WALL = 1.3;
    private static final double BEAD = 2.6;
    /** How far in from its tread's edge its shoulder is, and how far down that is. */
    private static final double SHOULDER = 1;

    /** It, its middle {@code at}. */
    public Mesh mesh(final Vec3 at) {
        final double seat = size.rimRadius() + GAP;
        final double top = size.radius();
        final double half = size.wide() / 2;
        final List<Spot> right = new ArrayList<>(List.of(new Spot(rim - BEAD, seat), new Spot(rim, seat)));
        right.addAll(wall(rim, seat + 1, half, tread + SHOULDER / 2, top - 1.5 * SHOULDER));
        right.add(new Spot(tread, top));
        final List<Spot> section = new ArrayList<>(right);
        for (int k = grooves - 1; k >= 0; k--) {
            final double middle = 2 * tread * (k + 1) / (grooves + 1) - tread;
            section.add(new Spot(middle + wide / 2, top));
            section.add(new Spot(middle + wide / 2, top - deep));
            section.add(new Spot(middle - wide / 2, top - deep));
            section.add(new Spot(middle - wide / 2, top));
        }
        section.addAll(other(right));
        final double under = top - deep - CROWN;
        final List<Spot> inside = new ArrayList<>(List.of(new Spot(rim - BEAD, seat + 2.5)));
        inside.addAll(wall(rim - WALL, seat + 4, half - WALL, tread - 1, under));
        final List<Spot> left = other(inside);
        for (int k = left.size() - 1; k >= 0; k--) {
            section.add(left.get(k));
        }
        for (int k = inside.size() - 1; k >= 0; k--) {
            section.add(inside.get(k));
        }
        return new Turned(section, at, ROUND).mesh();
    }

    /** A wall's bulge, from {@code from} out at {@code low} by way of {@code most} to {@code to} at {@code high}. */
    private List<Spot> wall(final double from, final double low, final double most, final double to,
                            final double high) {
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k <= STEPS; k++) {
            final double share = (double) k / STEPS;
            final double between = from + (to - from) * share;
            final double bulge = most - (from + to) / 2;
            all.add(new Spot(between + bulge * Math.sin(Math.PI * share), low + (high - low) * share));
        }
        return all;
    }

    /** The same on the other side, the other way round. */
    private List<Spot> other(final List<Spot> right) {
        final List<Spot> all = new ArrayList<>();
        for (int k = right.size() - 1; k >= 0; k--) {
            all.add(new Spot(-right.get(k).u(), right.get(k).v()));
        }
        return all;
    }
}
