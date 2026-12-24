package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import melons.innocent.grounds.core.Relief;

import java.util.List;
import java.util.stream.Stream;

/**
 * One block seen from straight above, from half way up, from low down and by somebody on foot, each from where it covers
 * as many pixels as the others: as many as it does from {@code above} metres straight over it.
 *
 * @param block the block
 * @param above from how far straight above it covers as many pixels as it is to
 * @param pixel a pixel of the picture it is seen on
 */
public record Alike(OnScreen block, double above, Pixel pixel) {

    /** How high somebody's eye is over the ground, in metres. */
    public static final double EYE = 1.7;

    private static final double METRE = 100;
    /** No view is quite straight down, or which way is up is lost. */
    private static final double STEEPEST = 89;
    private static final double NEAR = 10;

    /** How many pixels it covers in every one of them. */
    public double pixels() {
        return block.pixels(above, 90, pixel);
    }

    /** Each of them, from the steepest to the lowest. */
    public List<From> all() {
        final double metres = block.afoot(pixels(), EYE, pixel);
        return Stream.concat(Stream.of(90.0, 45.0, 15.0, 5.0).map(angle -> new From(angle, block.metres(pixels(), angle,
                pixel), false)), Stream.of(new From(block.over(metres, EYE), metres, true))).toList();
    }

    /**
     * Where it is seen from.
     *
     * @param angle  how many degrees over level
     * @param metres how far off
     * @param afoot  whether it is by somebody on foot, looking level, their eye {@link #EYE} over the ground at the
     *               block's middle; else its middle is looked at, half way up what stands there
     */
    public record From(double angle, double metres, boolean afoot) {

        /**
         * The camera there, facing {@code round} as a compass has it, for a picture {@code tall} pixels tall whose
         * pixels are {@code of}'s, or {@code times} smaller, so that the block is as many times as large.
         */
        public Camera camera(final Relief land, final Alike of, final double round, final double tall,
                             final double times) {
            final double over = afoot ? EYE : of.block().high() / 2;
            return new Orbit(new Vec3(0, land.high(0, 0) + over * METRE, 0), round, afoot ? 0 : Math.min(angle,
                    STEEPEST), metres * METRE).camera(of.pixel().field(tall, times), NEAR);
        }
    }
}
