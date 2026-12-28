package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where a live axle's gears are and which way round they go in it, front or rear alike: the propeller shaft comes to
 * them from behind or from ahead, its pinion over the crown wheel's middle or under it.
 *
 * @param called  what goes before their names
 * @param middle  the crown wheel's middle
 * @param housing the axle's housing
 * @param gears   how big they are
 * @param round   how far round the shafts in the axle's tubes are
 * @param inner   how far from the middle those begin
 * @param way     which way along the propeller shaft is from them: one ahead, less one behind
 * @param up      which way the pinion is off the middle: one over it, less one under
 * @param hand    which side of its pinion the crown wheel is on: one on the right, less one on the left
 */
public record Geared(String called, Vec3 middle, Housing housing, AxleDrive.Gears gears, double round, double inner,
                     int way, int up, int hand) {

    /** How far round the crown wheel is that what goes round it was shaped to: the heavy front axle's. */
    private static final double SHAPED = 12.38;

    /** Gears whose pinion turns as the engine does, the crown wheel on the side that then turns the wheels ahead. */
    public Geared(final String called, final Vec3 middle, final Housing housing, final AxleDrive.Gears gears,
           final double round, final double inner, final int way, final int up) {
        this(called, middle, housing, gears, round, inner, way, up, -way);
    }

    /** How many times as big as that the crown wheel is. */
    public double big() {
        return gears.crown() / SHAPED;
    }

    /**
     * The place {@code off} from the middle toward the propeller shaft, {@code over} toward the pinion's side of it,
     * and {@code right} of it, tipped as the pinion's line is.
     */
    public Vec3 at(final double off, final double over, final double right) {
        final double tipped = Math.toRadians(housing.tipped());
        final double high = up * over;
        return middle.plus(new Vec3(right, off * Math.sin(tipped) + high * Math.cos(tipped),
                way * (off * Math.cos(tipped) - high * Math.sin(tipped))));
    }

    /** The place {@code off} on the pinion's line. */
    public Vec3 nose(final double off) {
        return at(off, housing.pinion(), 0);
    }
}
