package melons.innocent.plants.leaf;

import java.util.ArrayList;
import java.util.List;

/**
 * How a blade's edge runs, by rule: which gives the blade laid flat, as finely as asked.
 */
public sealed interface Outline {

    /** The blade laid flat, {@code fine} points to its edge where it is plainest, and more where it is asked. */
    Flat flat(int fine);

    /**
     * Lobes spread from the blade's foot as the fingers of a hand: a fig's.
     *
     * @param lobes  how many, an odd number, the middle one the longest
     * @param spread how far round from the tip the outermost lobe points, degrees
     * @param deep   how far in between two lobes the edge comes, of the blade's length: nothing, no lobes at all
     * @param slim   how narrow a lobe is: the higher, the narrower
     * @param outer  how long the outermost lobes are, of the middle one
     * @param back   how far behind its foot the blade's two rounded shoulders reach, of its length
     */
    record Palmate(int lobes, double spread, double deep, double slim, double outer, double back)
            implements Outline {

        private static final int RINGS = 3;

        @Override
        public Flat flat(final int fine) {
            final int round = Math.max(24, fine);
            final List<double[]> points = new ArrayList<>();
            final List<int[]> triangles = new ArrayList<>();
            points.add(new double[] {0, 0, 0});
            for (int step = 0; step < round; step++) {
                final double turned = -Math.PI + 2 * Math.PI * (step + 0.5) / round;
                final double far = far(turned);
                for (int ring = 1; ring <= RINGS; ring++) {
                    final double out = (double) ring / RINGS;
                    points.add(new double[] {Math.sin(turned) * far * out, Math.cos(turned) * far * out, out});
                }
            }
            for (int step = 0; step < round - 1; step++) {
                final int here = 1 + step * RINGS;
                final int next = here + RINGS;
                triangles.add(new int[] {0, here, next});
                for (int ring = 0; ring + 1 < RINGS; ring++) {
                    triangles.add(new int[] {here + ring, here + ring + 1, next + ring + 1});
                    triangles.add(new int[] {here + ring, next + ring + 1, next + ring});
                }
            }
            return new Flat(points, triangles);
        }

        /** How far from the foot the edge is, the way {@code turned} round from the tip, of the blade's length. */
        double far(final double turned) {
            final double reach = Math.toRadians(spread);
            final int middle = (lobes - 1) / 2;
            double far = Math.abs(turned) <= reach ? 1 - deep
                    : back * 0.3 + (1 - deep - back * 0.3)
                            * Math.max(0, 1 - (Math.abs(turned) - reach) / (Math.PI - reach) * 2.4);
            // two rounded shoulders behind the foot, and a notch between them where the stalk comes in
            far = Math.max(far, back * (0.3 + 0.7 * Math.sin(Math.PI - Math.abs(turned))));
            for (int lobe = 0; lobe < lobes; lobe++) {
                final double off = middle == 0 ? 0 : (double) (lobe - middle) / middle;
                final double points = reach * off;
                final double tall = 1 - (1 - outer) * off * off;
                final double within = Math.cos(Math.max(-Math.PI / 2, Math.min(Math.PI / 2,
                        (turned - points) * slim)));
                far = Math.max(far, tall * Math.pow(Math.max(0, within), 0.8));
            }
            return far;
        }
    }

    /**
     * Rounded lobes to either side of one middle rib: an oak's.
     *
     * @param lobes  how many to each side
     * @param deep   how far in between two lobes the edge comes, of the blade's half width there
     * @param widest how far along the blade is widest, of its length
     * @param foot   how wide it still is at its foot, of its widest: an oak's narrows to two small ears
     */
    record Pinnate(int lobes, double deep, double widest, double foot) implements Outline {

        private static final int EACH = 2;

        @Override
        public Flat flat(final int fine) {
            final int steps = Math.max(lobes * EACH, fine * lobes / 8);
            final List<double[]> points = new ArrayList<>();
            final List<int[]> triangles = new ArrayList<>();
            for (int step = 0; step <= steps; step++) {
                final double along = (double) step / steps;
                final double half = half(along);
                points.add(new double[] {-half, along, 1});
                points.add(new double[] {-half / 2, along, 0.5});
                points.add(new double[] {0, along, 0});
                points.add(new double[] {half / 2, along, 0.5});
                points.add(new double[] {half, along, 1});
            }
            for (int step = 0; step < steps; step++) {
                for (int strip = 0; strip < 4; strip++) {
                    final int here = step * 5 + strip;
                    triangles.add(new int[] {here, here + 1, here + 6});
                    triangles.add(new int[] {here, here + 6, here + 5});
                }
            }
            return new Flat(points, triangles);
        }

        /** How far from the middle rib the edge is, so far {@code along}, of the blade's length. */
        double half(final double along) {
            final double rising = along < widest ? foot + (1 - foot) * Math.sin(Math.PI / 2 * along / widest)
                    : Math.sqrt(Math.max(0, 1 - Math.pow((along - widest) / (1 - widest), 2.4)));
            final double ends = Math.min(1, along * 14) * Math.min(1, (1 - along) * 9);
            final double lobed = 0.5 - 0.5 * Math.cos(2 * Math.PI * lobes * (1 - along));
            // its tip is a lobe of its own, whatever the lobes to its sides do
            final double tipped = along > 1 - 0.5 / lobes ? 1 : lobed;
            return 0.5 * rising * Math.sqrt(ends) * (1 - deep * (1 - tipped));
        }
    }
}
