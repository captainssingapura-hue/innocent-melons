package melons.innocent.frame.trailer.spec;

/**
 * A brace from one beam to the other, slanting back, that keeps a frame square: a channel lying on its flanges. In
 * centimetres.
 *
 * @param name  what it is called
 * @param right whether its front end is at the right beam
 * @param front where the foremost of it is along the frame
 * @param back  where the hindmost is
 * @param top   how high its top is over the ground
 * @param wide  how wide it is, square to its length
 * @param deep  how deep it is
 */
public record SlantBrace(String name, boolean right, double front, double back, double top, double wide,
                         double deep) {

    private static final int TRIES = 60;

    public SlantBrace {
        if (front <= back || wide <= 0 || deep <= 0) {
            throw new IllegalArgumentException(name + ": from ahead to behind, and some size");
        }
    }

    /** How long its cut end is along a beam, the beams {@code apart} apart: longer the less it goes straight across. */
    public double cut(final double apart) {
        double end = wide;
        for (int k = 0; k < TRIES; k++) {
            end = wide * Math.hypot(apart, front - back - end) / apart;
        }
        return end;
    }
}
