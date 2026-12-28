package melons.innocent.frame.trailer.spec;

/**
 * How big an I-beam is outside: rolled in one, or welded up of three plates. How thick its web is is said apart, as
 * every sheet's is. In centimetres.
 *
 * @param high   how high it is
 * @param wide   how wide its flanges are
 * @param flange how thick those are
 */
public record IBeamSize(double high, double wide, double flange) {

    public IBeamSize {
        if (flange <= 0 || wide <= flange || high <= 3 * flange) {
            throw new IllegalArgumentException("an I-beam with a web between its flanges: " + high + " by " + wide);
        }
    }
}
