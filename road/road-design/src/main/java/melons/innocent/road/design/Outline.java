package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Vector;

import java.util.List;

/**
 * The edge round a piece of ground, as places one after another, going round with the clock.
 *
 * @param points them, the last not the first again
 */
public record Outline(List<Sweep.Spot> points) implements Vector<Sweep.Spot> {

    public Outline {
        points = List.copyOf(points);
    }

    /** How far within it a place is; below nothing, outside it. */
    public double within(final double x, final double z) {
        boolean in = false;
        double near = Double.POSITIVE_INFINITY;
        for (int k = 0; k < points.size(); k++) {
            final Sweep.Spot a = points.get(k);
            final Sweep.Spot b = points.get((k + 1) % points.size());
            if (a.z() > z != b.z() > z && x < (b.x() - a.x()) * (z - a.z()) / (b.z() - a.z()) + a.x()) {
                in = !in;
            }
            near = Math.min(near, from(a, b, x, z));
        }
        return in ? near : -near;
    }

    /** How clear of it {@code sweep} keeps, at the least: as far from its ends as it is to be clear, and on. */
    double clear(final Sweep sweep, final double wanted) {
        final Sweep.Spot start = sweep.points().getFirst();
        final Sweep.Spot end = sweep.points().getLast();
        return sweep.points().stream().filter(spot -> spot.from(start) > wanted && spot.from(end) > wanted)
                .mapToDouble(spot -> within(spot.x(), spot.z())).min().orElse(wanted);
    }

    /** Whether it goes over itself anywhere. */
    public boolean crossed() {
        final int many = points.size();
        for (int i = 0; i < many; i++) {
            for (int j = i + 2; j < many; j++) {
                if ((i > 0 || j < many - 1) && meet(points.get(i), points.get(i + 1), points.get(j), points.get((j + 1)
                        % many))) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean meet(final Sweep.Spot a, final Sweep.Spot b, final Sweep.Spot c, final Sweep.Spot d) {
        return side(a, b, c) * side(a, b, d) < 0 && side(c, d, a) * side(c, d, b) < 0;
    }

    /** Which side of the way from {@code a} to {@code b} a place is on, and how far, as much as they are apart. */
    private double side(final Sweep.Spot a, final Sweep.Spot b, final Sweep.Spot c) {
        return (b.x() - a.x()) * (c.z() - a.z()) - (b.z() - a.z()) * (c.x() - a.x());
    }

    private double from(final Sweep.Spot a, final Sweep.Spot b, final double x, final double z) {
        final double dx = b.x() - a.x();
        final double dz = b.z() - a.z();
        final double square = dx * dx + dz * dz;
        final double on = square == 0 ? 0 : Math.clamp(((x - a.x()) * dx + (z - a.z()) * dz) / square, 0, 1);
        return StrictMath.hypot(a.x() + on * dx - x, a.z() + on * dz - z);
    }
}
