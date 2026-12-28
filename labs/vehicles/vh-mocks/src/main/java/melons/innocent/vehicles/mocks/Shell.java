package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * The body of what goes on wheels, from end to end, with an arch cut through it over every wheel in its way.
 *
 * @param back   its hind end
 * @param front  its front end
 * @param low    how low it comes, along it
 * @param high   how high it goes
 * @param half   how far out, either side
 * @param tucked how far out its foot is, of that
 * @param arches the arches over its wheels
 */
record Shell(double back, double front, Line low, Line high, Line half, double tucked, List<Arch> arches) {

    /** How many flat pieces an arch is round. */
    private static final int ROUND = 10;

    /**
     * One arch, right through from side to side.
     *
     * @param along  where its middle is
     * @param up     how high that is
     * @param radius how far round it
     */
    record Arch(double along, double up, double radius) {

        private double over(final double at) {
            return up + Math.sqrt(Math.max(0, radius * radius - (at - along) * (at - along)));
        }

        private boolean has(final double at) {
            return Math.abs(at - along) < radius;
        }

        /** Its top. */
        double top() {
            return up + radius;
        }
    }

    Mesh mesh() {
        final TreeSet<Double> places = new TreeSet<>(List.of(back, front));
        for (final Line line : List.of(low, high, half)) {
            for (final double at : line.places()) {
                places.add(Math.clamp(at, back, front));
            }
        }
        for (final Arch arch : arches) {
            for (int step = 0; step <= ROUND; step++) {
                places.add(Math.clamp(arch.along() - arch.radius() * Math.cos(Math.PI * step / ROUND), back, front));
            }
        }
        final List<Rib> ribs = new ArrayList<>();
        places.forEach(at -> ribs.addAll(ribs(at)));
        return new Loft(0, ribs).mesh();
    }

    /** The rib at {@code at}; or two, where an arch begins or ends there. */
    private List<Rib> ribs(final double at) {
        for (final Arch arch : arches) {
            if (Math.abs(Math.abs(at - arch.along()) - arch.radius()) < 1e-6) {
                final Rib clear = rib(at, low.at(at));
                final Rib cut = rib(at, Math.max(low.at(at), arch.up()));
                return at < arch.along() ? List.of(clear, cut) : List.of(cut, clear);
            }
        }
        return List.of(rib(at, arches.stream().filter(arch -> arch.has(at)).mapToDouble(arch -> arch.over(at))
                .reduce(low.at(at), Math::max)));
    }

    private Rib rib(final double at, final double foot) {
        final double out = half.at(at);
        return new Rib(at, Math.min(foot, high.at(at)), high.at(at), foot > low.at(at) ? out : out * tucked, out);
    }
}
