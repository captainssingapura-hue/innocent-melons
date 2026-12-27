package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.function.UnaryOperator;

/**
 * A combustion chamber in the head, over its bore: its roof, a pent one of two planes falling from a ridge along the
 * bank, or a wedge's one plane ({@link Roofed}), and the band of the bore's wall carried up into the head round it,
 * from the deck to the roof. Formed in its cylinder's own frame ({@link HeadFigures}), carried where it is told. Either
 * as the head has it, its surfaces facing into the chamber, open at the deck to the bore below; or whole, closed across
 * the deck and facing out, as the charge burning in it fills it.
 *
 * @param head how the head is laid out
 */
record Chamber(Roofed head) {

    /** How many rings out from the bore's axis its roof is drawn in, and how many points round. */
    static final int RINGS = 8;
    static final int ROUND = 32;

    /** As the head has it, carried by {@code placed}: cast, {@link Roof}, and open at the deck. */
    Mesh roofed(final UnaryOperator<Vec3> placed) {
        return new Roof(this, placed).mesh();
    }

    /** What it holds, in its cylinder's own frame: closed across the deck, facing out. */
    Mesh filled() {
        final Forming forming = new Forming(new Vec3(0, head.ridge() / 2, 0));
        final double r = head.radius();
        final int[][] roof = new int[RINGS + 1][ROUND];
        for (int i = 0; i <= RINGS; i++) {
            for (int j = 0; j < ROUND; j++) {
                roof[i][j] = forming.point(on(r * i / RINGS, j), new Vec3(0, 1, 0));
            }
        }
        final int[] low = new int[ROUND];
        final int[] high = new int[ROUND];
        final int[] floor = new int[ROUND];
        for (int j = 0; j < ROUND; j++) {
            final Vec3 edge = on(r, j);
            final Vec3 foot = new Vec3(edge.x(), 0, edge.z());
            low[j] = forming.point(foot, foot);
            high[j] = forming.point(edge, foot);
            floor[j] = forming.point(foot, new Vec3(0, -1, 0));
        }
        final int middle = forming.point(new Vec3(0, 0, 0), new Vec3(0, -1, 0));
        for (int j = 0; j < ROUND; j++) {
            final int n = (j + 1) % ROUND;
            for (int i = 0; i < RINGS; i++) {
                forming.triangle(roof[i][j], roof[i + 1][j], roof[i + 1][n]);
                forming.triangle(roof[i][j], roof[i + 1][n], roof[i][n]);
            }
            forming.triangle(low[j], high[j], high[n]);
            forming.triangle(low[j], high[n], low[n]);
            forming.triangle(middle, floor[j], floor[n]);
        }
        return forming.formed();
    }

    /** The roof's point {@code reach} out from the bore's axis, {@code j}th of the way round. */
    Vec3 on(final double reach, final int j) {
        final double t = 2 * Math.PI * j / ROUND;
        final double u = reach * Math.cos(t);
        return new Vec3(u, head.roof(u), reach * Math.sin(t));
    }
}
