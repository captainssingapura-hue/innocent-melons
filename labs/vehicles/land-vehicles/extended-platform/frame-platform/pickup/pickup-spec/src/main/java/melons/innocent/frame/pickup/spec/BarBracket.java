package melons.innocent.frame.pickup.spec;

/**
 * What an anti-roll bar turns in, on a crossmember: at each side a saddle round the bar's rubber, under a shelf
 * standing out ahead of the crossmember. In centimetres.
 *
 * @param name        what it is called
 * @param crossmember which crossmember it is on
 * @param out         how far out the saddles' middles are
 * @param up          how high the bar's middle is over the ground
 * @param along       where the bar runs along the frame, ahead of the front axle
 * @param round       how far round the rubber is
 * @param wide        how wide a saddle is
 */
public record BarBracket(String name, String crossmember, double out, double up, double along, double round,
                         double wide) {
}
