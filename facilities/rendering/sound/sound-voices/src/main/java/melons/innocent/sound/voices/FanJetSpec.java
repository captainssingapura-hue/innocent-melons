package melons.innocent.sound.voices;

/**
 * The jets of an airliner as their voice needs them. How loud each part is is Claude's estimate.
 *
 * @param turns  how fast the fan of each turns at the most, in turns a minute
 * @param many   how many there are, no two quite as fast
 * @param blades how many blades a fan has
 * @param whine  how loud those are, flat out
 * @param buzz   how loud they are besides once their tips go faster than sound
 * @param roar   how loud what streams out is, flat out
 */
public record FanJetSpec(double turns, int many, int blades, double whine, double buzz, double roar) {

    public FanJetSpec {
        if (!(turns > 0 && turns < 50_000 && many > 0 && blades > 0 && whine >= 0 && buzz >= 0 && roar >= 0)) {
            throw new IllegalArgumentException("jets turning, whining and roaring: " + turns + ", " + many + ", "
                    + blades + ", " + whine + ", " + buzz + ", " + roar);
        }
    }

    /** Those of one, its fans turning so fast at the most, each with so many blades. */
    public FanJetSpec(final double turns, final int many, final int blades) {
        this(turns, many, blades, 0.035, 0.03, 1.1);
    }
}
