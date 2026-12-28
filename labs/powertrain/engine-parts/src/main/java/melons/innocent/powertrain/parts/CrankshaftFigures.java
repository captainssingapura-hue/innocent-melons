package melons.innocent.powertrain.parts;

import melons.innocent.parts.core.Made;

import java.util.List;
import java.util.Optional;

/**
 * What a crankshaft is made to, in centimetres, seen along itself: across, and up, at rest.
 *
 * @param mains  its main journals
 * @param cranks its throws, each its pins and the webs either side of them
 * @param cheeks how its webs go round what they join
 * @param ends   what is on it past its last bearings
 * @param round  how many flat sides it is round in
 * @param made   what it is made of
 */
public record CrankshaftFigures(List<OnCrank.Journal> mains, List<Throwing> cranks, Cheeks cheeks, List<OnCrank> ends,
                                int round, Made made) {

    public CrankshaftFigures {
        mains = List.copyOf(mains);
        cranks = List.copyOf(cranks);
        ends = List.copyOf(ends);
    }

    /**
     * One throw.
     *
     * @param pins its pins
     * @param webs the webs that hold them out
     */
    public record Throwing(List<OnCrank.Journal> pins, List<Web> webs) {
        public Throwing {
            pins = List.copyOf(pins);
            webs = List.copyOf(webs);
        }
    }

    /**
     * A web, from the crank's axis out round a pin.
     *
     * @param pin    the middle of its pin, seen along the crank
     * @param from   where along the crank it begins
     * @param to     where it ends
     * @param weight what it carries to balance the crank, if anything
     */
    public record Web(OnCrank.Journal pin, double from, double to, Optional<Weight> weight) {
    }

    /**
     * A weight on a web, a sector of a round.
     *
     * @param towards the way its middle is from the crank's axis, in radians round from straight up
     * @param spread  how far round either way of that it goes, in degrees
     * @param reach   how far from the axis it reaches
     * @param steps   how many flat sides it is in
     */
    public record Weight(double towards, double spread, double reach, int steps) {
    }

    /**
     * How its webs go round what they join.
     *
     * @param pin   how far past a pin
     * @param main  how far round the crank's axis
     * @param steps how many flat sides
     */
    public record Cheeks(double pin, double main, int steps) {
    }
}
