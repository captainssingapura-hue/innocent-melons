package melons.innocent.sound.voices;

/**
 * The gas turbines of an aircraft as their voice needs them. They burn all the time, so there is no beat in them: a
 * whine from what spins, and a roar from what burns and streams out.
 *
 * <p>How fast they spin is what is written of a helicopter's of 1,400 kW; what is heard of that, and how loud, are
 * Claude's estimates.
 *
 * @param turns how fast the core of each spins at the most, in turns a minute
 * @param many  how many there are, no two quite as fast
 * @param sings how many times a turn of its core each whines
 * @param whine how loud that is, flat out
 * @param roar  how loud what burns and streams out is, flat out
 */
public record GasTurbine(double turns, int many, int sings, double whine, double roar) {

    public GasTurbine {
        if (!(turns > 0 && turns < 50_000 && many > 0 && sings > 0 && whine >= 0 && roar >= 0)) {
            throw new IllegalArgumentException("turbines spinning, whining and roaring: " + turns + ", " + many + ", "
                    + sings + ", " + whine + ", " + roar);
        }
    }

    /** Two of a middling helicopter's. */
    public GasTurbine() {
        this(44_700, 2, 4, 0.036, 0.8);
    }
}
