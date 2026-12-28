package melons.innocent.powertrain.gearing;

/**
 * A clutch between an engine and a gearbox.
 *
 * @param grips    how hard it can turn the gearbox before it slips, in newton metres
 * @param heavy    how hard its disc is to speed up, with the shaft it is on, in kilogram square metres
 * @param launches how far over its idle it lets the engine rev as it moves off, the pedal all the way down, in turns a
 *                 minute
 * @param gently   how far down the pedal counts at most while it moves off, a share of one
 */
public record Clutch(double grips, double heavy, double launches, double gently) {

    /** Over how many turns a minute more than that it closes. */
    private static final double CLOSES = 300;

    public Clutch {
        if (!(grips > 0 && heavy > 0 && launches >= 0 && gently > 0 && gently <= 1)) {
            throw new IllegalArgumentException("a clutch that grips: " + grips + ", " + heavy);
        }
    }

    /**
     * How far it is closed as it slips, a share of one: the more, the faster the engine turns over what it is let. With
     * the pedal up it is not closed at all, however fast the engine turns, unless the gearbox turns faster.
     *
     * @param revs   how fast the engine turns
     * @param turned how fast the gearbox's first shaft does
     * @param idle   how fast the engine idles
     * @param down   how far down the pedal is
     */
    double slipping(final double revs, final double turned, final double idle, final double down) {
        return down <= 0 && turned <= revs ? 0 : Math.clamp((Math.max(revs, turned) - idle - launches * down) / CLOSES,
                0, 1);
    }
}
