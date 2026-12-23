package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.view.TrueSize;
import melons.innocent.grounds.core.Relief;

/**
 * Where a piece is looked at from: how far its middle is from the eye, how high over level the eye stands as seen from
 * there, and which way round. Straight down is ninety degrees, or as near as a view goes.
 *
 * @param metres how far off the eye is
 * @param over   how many degrees over level it is
 * @param round  which way the eye faces, as a compass has it: at nothing it is south of the piece and faces north
 */
public record Vantage(double metres, double over, double round) {

    private static final double METRE = 100;
    /** How near the camera begins to see, in centimetres. */
    private static final double NEAR = 10;
    private static final double STEEPEST = 89;
    /** How high over the ground at its middle a piece is looked at, in metres. */
    private static final double MIDDLE = 4;
    /** How much of a picture's width a piece takes up, enlarged to fill it; and the least it is ever enlarged. */
    private static final double FILLED = 0.85;
    private static final double LEAST = 2;

    public Vantage {
        if (!(metres > 0) || !(over >= 0 && over <= 90)) {
            throw new IllegalArgumentException("looked at from some way off, level or from above: " + metres + " m, "
                    + over + " degrees");
        }
    }

    /**
     * The camera there, looking at the middle of {@code land}, for a picture {@code pixels} tall in which the piece is
     * {@code times} as large as {@code size} has it.
     */
    public Camera camera(final Relief land, final TrueSize size, final int pixels, final double times) {
        return new Orbit(new Vec3(0, land.high(0, 0) + MIDDLE * METRE, 0), round, Math.min(over, STEEPEST), metres
                * METRE).camera(size.field(pixels, times), NEAR);
    }

    /** How many times as large as true a piece {@code across} metres wide is, to fill a picture {@code wide} pixels. */
    public double filling(final TrueSize size, final double across, final int wide) {
        return Math.max(LEAST, FILLED * wide / size.pixels(across, metres));
    }
}
