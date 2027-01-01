package melons.innocent.core.vehicles;

/**
 * Jet engines, each with a large fan before it that most of the air goes round it from. What an aeroplane's sheet says
 * of the fans themselves is where its propellers would be. In newtons and kilograms.
 *
 * @param many    how many there are
 * @param newtons how hard each pulls at the most, standing by the sea
 * @param bypass  how many times as much air goes round it as through it
 * @param fuel    how much fuel there is
 * @param backs   how many of them, the innermost, can have what they blow turned ahead
 */
public record FanJet(int many, double newtons, double bypass, double fuel, int backs) implements Fed {

    /** How fast one blows the air back, flat out and standing, in metres a second. */
    private static final double BLOWS = 290;

    public FanJet {
        if (!(backs >= 0 && backs <= many && many > 0 && newtons > 0 && bypass > 0 && fuel >= 0)) {
            throw new IllegalArgumentException("a jet pulls: " + many + ", " + newtons + ", " + bypass + ", " + fuel);
        }
    }

    /** Of which all can. */
    public FanJet(final int many, final double newtons, final double bypass, final double fuel) {
        this(many, newtons, bypass, fuel, many);
    }

    /** Whether the {@code k}th from the left can, the first nought. */
    public boolean backs(final int k) {
        return Math.abs(2 * k + 1 - many) < backs;
    }

    /** What they give the air they blow back, standing by the sea. */
    @Override
    public double limit() {
        return many * newtons * BLOWS / 2;
    }
}
