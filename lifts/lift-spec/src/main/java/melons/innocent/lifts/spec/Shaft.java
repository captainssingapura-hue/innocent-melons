package melons.innocent.lifts.spec;

/**
 * The room there is for a bank of lifts, clear inside its walls, in centimetres: an oblong in plan, its doors along its
 * front.
 *
 * @param wide from side to side
 * @param deep from back to front
 * @param over from the highest landing up to whatever is over the shaft
 */
public record Shaft(double wide, double deep, double over) {

    public Shaft {
        if (!(wide > 0) || !(deep > 0) || !(over > 0)) {
            throw new IllegalArgumentException("a shaft of some size, not " + wide + " by " + deep + ", " + over
                    + " over it");
        }
    }

    /** One with as much room over it as may be wanted. */
    public Shaft(final double wide, final double deep) {
        this(wide, deep, Double.POSITIVE_INFINITY);
    }
}
