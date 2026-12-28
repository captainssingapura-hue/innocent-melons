package melons.innocent.frame.pickup.spec;

import java.util.List;

/**
 * What holds a fuel tank at one end, on a crossmember: at each place out, an upright plate on the crossmember's side
 * toward the tank, a tongue from it over the tank, and room under that for a strap's end. In centimetres.
 *
 * @param name        what it is called
 * @param crossmember which crossmember it is on
 * @param outs        how far to the right of the frame's middle each plate is; to the left less than nought
 * @param bottom      how high the plates begin over the ground
 * @param top         how high they end
 * @param tongue      how high the tongues' undersides are
 * @param reach       how far the tongues reach ahead of the plates; behind them, less than nought
 * @param strap       how high a strap is bolted
 */
public record TankBracket(String name, String crossmember, List<Double> outs, double bottom, double top,
                          double tongue, double reach, double strap) {

    public TankBracket {
        outs = List.copyOf(outs);
        if (!(bottom < strap && strap < tongue && tongue < top)) {
            throw new IllegalArgumentException("a strap's end under the tongue: " + strap + ", " + tongue);
        }
    }
}
