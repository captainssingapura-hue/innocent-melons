package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Any shape at all as a mesh, made by asking it the one question and nothing else, so what is seen is what an engine is
 * told. The box round it is cut in eight over and over, and only where its surface may be; each small cell the surface
 * goes through has one spot of it, put where the ways the surface faces about it agree, so that an edge stays sharp.
 *
 * @param form   the shape
 * @param bounds the box round it
 * @param cells  how many cells its longest way is cut into, a power of two
 */
record Contoured(Form form, Bounds bounds, int cells) {

    /** A corner of the small cells, or the cell whose least corner it is, by its number each way. */
    private record At(int across, int up, int along) {

        At by(final int corner) {
            return new At(across + (corner & 1), up + (corner >> 1 & 1), along + (corner >> 2 & 1));
        }
    }

    /** Where the surface crosses an edge between two corners, and which way it faces there. */
    private record Crossing(Spot at, Spot faces) {
    }

    private double side() {
        return bounds.size() * 1.02 / cells;
    }

    /** What has been asked so far, so that no corner is asked of twice. */
    private final class Asked {

        private final Map<At, Double> far = new HashMap<>();
        private final Map<At, Spot> spots = new HashMap<>();

        private Spot corner(final At at) {
            return bounds.middle().plus(new Spot(at.across() - cells / 2.0, at.up() - cells / 2.0,
                    at.along() - cells / 2.0).times(side()));
        }

        private double far(final At at) {
            return far.computeIfAbsent(at, corner -> form.off(corner(corner)).far());
        }

        private boolean crossed(final At one, final At other) {
            return far(one) < 0 != far(other) < 0;
        }

        private Crossing crossing(final At one, final At other) {
            final double share = far(one) / (far(one) - far(other));
            Spot at = corner(one).plus(corner(other).minus(corner(one)).times(share));
            final Form.Off off = form.off(at);
            at = at.minus(off.out().times(off.far()));
            return new Crossing(at, off.out());
        }

        /** Cuts the cube of {@code size} cells from {@code at}, and gives each small cell a spot of the surface. */
        private void cut(final At at, final int size) {
            final Spot middle = corner(at).plus(new Spot(size, size, size).times(side() / 2));
            if (Math.abs(form.off(middle).far()) > size * side() * Math.sqrt(3) / 2 + 1e-6) {
                return;
            }
            if (size > 1) {
                for (int corner = 0; corner < 8; corner++) {
                    cut(new At(at.across() + (corner & 1) * size / 2, at.up() + (corner >> 1 & 1) * size / 2,
                            at.along() + (corner >> 2 & 1) * size / 2), size / 2);
                }
                return;
            }
            final List<Crossing> crossings = new ArrayList<>();
            for (int corner = 0; corner < 8; corner++) {
                for (int way = 1; way < 8; way <<= 1) {
                    if ((corner & way) == 0 && crossed(at.by(corner), at.by(corner | way))) {
                        crossings.add(crossing(at.by(corner), at.by(corner | way)));
                    }
                }
            }
            if (!crossings.isEmpty()) {
                spots.put(at, agreed(crossings));
            }
        }
    }

    /** The spot that lies on all the planes the surface is at its crossings, or as near to all of them as may be. */
    private Spot agreed(final List<Crossing> crossings) {
        Spot at = crossings.stream().map(Crossing::at).reduce(Spot::plus).orElseThrow().times(1.0 / crossings.size());
        for (int step = 0; step < 30; step++) {
            Spot by = new Spot(0, 0, 0);
            for (final Crossing crossing : crossings) {
                by = by.plus(crossing.faces().times(crossing.at().minus(at).dot(crossing.faces())));
            }
            at = at.plus(by.times(1.0 / crossings.size()));
        }
        return at;
    }

    Mesh mesh() {
        final Asked asked = new Asked();
        asked.cut(new At(0, 0, 0), cells);
        final Forming forming = new Forming(vec(bounds.middle()));
        for (final At at : List.copyOf(asked.spots.keySet())) {
            for (int way = 0; way < 3; way++) {
                final At next = at.by(1 << way);
                if (asked.crossed(at, next)) {
                    faced(asked, at, way, asked.crossing(at, next).faces(), forming);
                }
            }
        }
        return forming.formed();
    }

    /** The four cells round the edge that goes {@code way} from {@code at}, joined by their spots. */
    private void faced(final Asked asked, final At at, final int way, final Spot faces, final Forming forming) {
        final int[][] round = {{0, 0}, {-1, 0}, {-1, -1}, {0, -1}};
        final List<Spot> spots = new ArrayList<>();
        for (final int[] by : round) {
            final int[] moved = {0, 0, 0};
            moved[(way + 1) % 3] = by[0];
            moved[(way + 2) % 3] = by[1];
            final Spot spot = asked.spots.get(new At(at.across() + moved[0], at.up() + moved[1],
                    at.along() + moved[2]));
            if (spot == null) {
                return;
            }
            spots.add(spot);
        }
        final int first = forming.point(vec(spots.getFirst()), vec(faces));
        spots.stream().skip(1).forEach(spot -> forming.point(vec(spot), vec(faces)));
        forming.faced(first, first + 1, first + 2);
        forming.faced(first, first + 2, first + 3);
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along());
    }
}
