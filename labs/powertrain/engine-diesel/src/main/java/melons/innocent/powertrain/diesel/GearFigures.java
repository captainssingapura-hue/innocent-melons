package melons.innocent.powertrain.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.powertrain.parts.IdlerShaft;

/**
 * What a diesel's gears are made to, from its crank up to its camshafts and out to its pumps and its compressor, all
 * behind its block, in centimetres, each length ahead from the block's rear face. The crank turns the first idler and
 * the oil pump; the first, the compressor and the second; the second, the fuel pump and the third; and a smaller gear
 * on the third, the fifth, which turns both camshafts. The fourth is only in engines that have a turbine in their
 * exhaust to help their crank.
 *
 * @param teeth  how many teeth each has
 * @param main   how those up to the third are cut
 * @param cams   how those from it to the camshafts are
 * @param levels where along the engine each lies
 * @param places which way each is from the one that turns it
 * @param wheels what is inside their teeth
 * @param idler  what each idler turns on
 * @param plate  what holds them
 * @param made   what they are made of
 */
public record GearFigures(Teeth teeth, Cut main, Cut cams, Levels levels, Places places, Wheels wheels,
                          IdlerShaft idler, Backing plate, Made made) {

    /**
     * How many teeth each has.
     *
     * @param crank      the crank's
     * @param first      the first idler
     * @param second     the second
     * @param third      the third, where the second turns it
     * @param small      the third, where it turns the fifth
     * @param fifth      the fifth
     * @param camshaft   a camshaft's
     * @param oil        the oil pump's
     * @param compressor the air compressor's
     * @param fuel       the fuel pump's
     */
    public record Teeth(int crank, int first, int second, int third, int small, int fifth, int camshaft, int oil,
                        int compressor, int fuel) {
    }

    /**
     * How teeth are cut.
     *
     * @param module how far across a gear is for each of its teeth
     * @param lean   how far round they go for each step along, on the crank and on what turns as it does
     */
    public record Cut(double module, double lean) {

        /** How far apart the middles of one of {@code one} teeth and one of {@code other} that it turns are. */
        public double apart(final int one, final int other) {
            return (one + other) * module / 2;
        }
    }

    /** So far along the engine, from {@code from} to {@code to}. */
    public record Level(double from, double to) {
        /** Its middle. */
        public double middle() {
            return (from + to) / 2;
        }

        /** How long it is. */
        public double wide() {
            return to - from;
        }
    }

    /**
     * Where along the engine they lie.
     *
     * @param inner  next to the block: the third's smaller, the fifth, and the camshafts'
     * @param middle the second, the third's larger, the compressor's and the fuel pump's; and the first
     * @param outer  the crank's and the oil pump's; and the first, as wide as both
     */
    public record Levels(Level inner, Level middle, Level outer) {
    }

    /**
     * Which way each is from the one that turns it, in degrees from straight up, to the right more than nought. The
     * fifth is between the camshafts, under them; the second is where the first and the third leave it, on the left.
     *
     * @param first      from the crank
     * @param third      from the fifth
     * @param oil        from the crank
     * @param compressor from the first
     * @param fuel       from the second
     */
    public record Places(double first, double third, double oil, double compressor, double fuel) {
    }

    /**
     * What is inside their teeth.
     *
     * @param slack  how much thinner each tooth is than its share
     * @param rim    how thick what its teeth stand on is
     * @param thin   the same of the crank's, which has bolts through it close under its teeth
     * @param web    how thick what is inside that is, as a share of the gear's width
     * @param holes  how many holes lighten it
     * @param hub    how far round its hub is
     * @param bore   how far round an idler's hole is
     * @param narrow how far round the hole in one that is on a shaft's end is
     * @param crank  how far round the hole in the crank's is
     * @param collar how far round the crank's is ahead of its teeth, over what holds it off the crank's flange
     * @param play   how far an idler can go along what it turns on
     * @param round  how many flat sides they are round in
     */
    public record Wheels(double slack, double rim, double thin, double web, int holes, double hub, double bore,
                         double narrow, double crank, double collar, double play, int round) {
    }

    /**
     * The plate behind the block they are held by.
     *
     * @param clear      how far the gears keep from what closes them in behind it, whose outline is its own
     * @param wall       how thick what goes round them is
     * @param thick      how thick it is
     * @param crank      how far round the crank's hole in it is
     * @param oil        the oil pump's
     * @param compressor the compressor's
     * @param fuel       the fuel pump's
     * @param made       what it is made of
     */
    public record Backing(double clear, double wall, double thick, double crank, double oil, double compressor,
                          double fuel, Made made) {
    }
}
