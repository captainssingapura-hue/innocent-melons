package melons.innocent.grounds.real;

/**
 * Where a walk over a place begins, unless the walk's own option says: in the air a third of the way from the highest
 * point toward the south-west corner, 600 m over the ground there, facing the highest point.
 */
public record Start(RealLand land) {

    public String at() {
        final double[] summit = land.heights().summit();
        final double across = (summit[0] - (summit[0] + land.place().wide() * 50) / 3) / 100;
        final double along = (summit[2] - (summit[2] + land.place().deep() * 50) / 3) / 100;
        final double yaw = Math.toDegrees(Math.atan2(summit[0] / 100 - across, summit[2] / 100 - along));
        return String.format(java.util.Locale.ROOT, "%.0f,%.0f,%.0f,600", across, along, yaw);
    }
}
