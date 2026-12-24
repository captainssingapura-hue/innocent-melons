package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Relief;

/**
 * A walk across a piece of land with nobody walking it: from one side of it toward the other, winding a little, at one
 * speed, the eye as high over the ground as a person's and looking the way it goes. The same every time, so two ways of
 * drawing the land are seen from the very same places, picture for picture.
 *
 * @param land   the land
 * @param facing which way it is crossed, as a compass has it
 * @param speed  how fast, in metres a second
 */
public record Stroll(Relief land, double facing, double speed) {

    /** How fast whoever walks a map walks, and runs, in metres a second. */
    public static final double WALKING = 3.2;
    public static final double RUNNING = 7.6;

    private static final double METRE = 100;
    private static final double EYE = 170;
    /** What the walks see from top to bottom, and how near the eye they begin to. */
    private static final double FIELD = 48;
    private static final double NEAR = 10;
    /** How much of the land it leaves at either side, how far aside it winds, and over how long a way. */
    private static final double LEFT = 0.12;
    private static final double ASIDE = 1_200;
    private static final double WINDS = 12_000;
    /** How far ahead the way it goes is taken from. */
    private static final double STEP = 100;

    /** How long it takes, in seconds. */
    public double lasts() {
        return land.side() * (1 - 2 * LEFT) / METRE / speed;
    }

    /** What is seen so many seconds after it set off; come to its end, it stands there. */
    public Camera camera(final double seconds) {
        final double gone = Math.clamp(seconds, 0, lasts()) * speed * METRE;
        final Vec3 at = at(gone);
        final Vec3 next = at(gone + STEP);
        final Vec3 ahead = new Vec3(next.x() - at.x(), 0, next.z() - at.z()).unit();
        final Vec3 up = new Vec3(0, 1, 0);
        return new Camera(new Vec3(at.x(), land.high(at.x(), at.z()) + EYE, at.z()), up.cross(ahead), up, ahead, FIELD,
                NEAR);
    }

    /** Where it is on the level, so far along. */
    private Vec3 at(final double gone) {
        final double along = gone - land.side() * (0.5 - LEFT);
        final double aside = ASIDE * Math.sin(2 * Math.PI * gone / WINDS);
        final double way = Math.toRadians(facing);
        return new Vec3(along * Math.sin(way) + aside * Math.cos(way), 0, along * Math.cos(way) - aside * Math.sin(
                way));
    }
}
