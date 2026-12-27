package melons.innocent.earth.globe;

/** An Earth nothing is known of the height of: level everywhere. */
public record Unmeasured() implements Relief {

    /** Fine enough that the round of the globe is seen as round. */
    private static final int FINEST = 3;

    @Override
    public double metres(final double north, final double east, final double apart) {
        return 0;
    }

    @Override
    public boolean known() {
        return false;
    }

    @Override
    public int finest() {
        return FINEST;
    }
}
